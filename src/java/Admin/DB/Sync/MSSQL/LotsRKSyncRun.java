package Admin.DB.Sync.MSSQL;

import Admin.DB.Write.SaveIntoBase;
import Admin.Servers.ServerDate;
import Utils.Utility;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Vector;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.apache.commons.lang.StringUtils;
import servlets.service.Loging;

public class LotsRKSyncRun implements Runnable {
    private final String Table;
    private ArrayList log;
    private ScheduledExecutorService Sheduler;

    public LotsRKSyncRun(String TableName, ScheduledExecutorService sheduler) {
        Table = TableName;
        log = new ArrayList();
        Sheduler = sheduler;
    }

    public void log_text(String mes) {
        log.add(mes);
        System.out.println(mes);
    }

    @Override
    public void run() {
        SyncLots lot = new SyncLots(Table, "mySql", "MSSql", false);
        if ("Run".equalsIgnoreCase(lot.GetStatus())) {
            log_text("Начата синхронизация таблицы " + Table + "  " + ServerDate.getDB_STR());
            long start = System.currentTimeMillis();
            if (!lot.GetWork()) {
                try {
                    lot.setWork(true);
                    log_text("Проверка состояния синхронизации таблицы");
                    HashMap currentTable = lot.getTablesSyncOptions(Table);
                    log_text("Статус синхронизации " + currentTable.get("Sync_Status"));
                    log_text("Получение данных таблиц и их объединение");
                    HashMap Data = lot.JoinData(lot.getDataSQL(), lot.getDataRQ());
                    log.addAll((ArrayList) Data.get("LOG"));
                    ArrayList d = (ArrayList) Data.get("SQL");
                    ArrayList sql_delete = (ArrayList) Data.get("Delete_SQL");
                    log_text("Удаление строк из таблицы mySQL строк " + sql_delete.size());
                    lot.DeleteSql(sql_delete);
                    ArrayList rq_delete = (ArrayList) Data.get("Delete_RQ");
                    log_text("Удаление строк из таблицы RQ строк " + rq_delete.size());
                    lot.DeleteRQ(rq_delete);
                    log_text("Добавление строк в таблицу mySQL строк " + d.size());
                    lot.writeSql(d);
                    ArrayList updateSql = (ArrayList) Data.get("UPDATE_SQL");
                    log_text("Обновление таблицы mySQL строк " + updateSql.size());
                    lot.UpdateSql(updateSql);
                    Vector rq = Utility.ArrayListToVector((ArrayList) Data.get("RQ"));
                    log_text("Добавление строк в таблицу MSSQL строк " + rq.size());
                    lot.writeMSSQL(rq);
                    long stop = System.currentTimeMillis() - start;
                    log_text("Завершена синхронизация " + Table + "  Время выполнения " + stop + " мс  " + ServerDate.getDB_STR());
                    currentTable.put("Duration", String.valueOf(stop));
                    currentTable.put("Sync_Status", "100");
                    currentTable.put("LastSync", ServerDate.getDB_STR());
                    currentTable.put("Work", "false");
                    SaveIntoBase st = new SaveIntoBase("mySql", "synctablesrq", lot.getControlServer());
                    HashMap usl = new HashMap();
                    usl.put("Name", Table);
                    st.UpdatePR(usl, currentTable, "control");
                    Loging.MS_DB_LOG(lot.getMainServer(), lot.getControlServer(), "Синхронизация таблицы " + Table, StringUtils.join(log, "\n"));
                } catch (Exception ex) {
                    log_text("ERROR: " + ex.getMessage());
                    Logger.getLogger(LotsRKSyncRun.class.getName()).log(Level.SEVERE, null, ex);
                } finally {
                    lot.setWork(false);
                }
            }
        } else {
            try {
                Loging.MS_DB_LOG(lot.getMainServer(), lot.getControlServer(), "Остановка синхронизации " + Table, StringUtils.join(log, "\n"));
                Sheduler.awaitTermination(30, TimeUnit.SECONDS);
                Sheduler.shutdown();
            } catch (InterruptedException ex) {
                Logger.getLogger(LotsRKSyncRun.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }
}
