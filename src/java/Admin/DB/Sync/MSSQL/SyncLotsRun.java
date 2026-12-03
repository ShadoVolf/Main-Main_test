package Admin.DB.Sync.MSSQL;

import Admin.Servers.ServerDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.apache.commons.lang.StringUtils;
import servlets.service.Loging;

public class SyncLotsRun implements Runnable {
    private final String Table;
    private ScheduledExecutorService Sheduler;
    private ArrayList log;

    public SyncLotsRun(String TableName, ScheduledExecutorService sheduler) {
        Sheduler = sheduler;
        Table = TableName;
        log = new ArrayList();
    }

    @Override
    public void run() {
        SyncLots lot = new SyncLots(Table);
        if ("Run".equalsIgnoreCase(lot.GetStatus())) {
            log.add("Begin " + Table + "  " + ServerDate.get());
            if (!lot.GetWork()) {
                try {
                    lot.setWork(true);
                    HashMap CurrentTable = lot.getTablesSyncOptions(Table);
                    ArrayList stepLog = lot.AddRowIndex(Table, CurrentTable, CurrentTable.get("Sync_Type").toString());
                    if (stepLog != null) {
                        log.addAll(stepLog);
                    }
                    log.add("End " + Table + "   " + ServerDate.get());
                    Loging.MS_DB_LOG(lot.getMainServer(), lot.getControlServer(), "Синхронизация таблицы " + Table, StringUtils.join(log, "\n"));
                } catch (Exception ex) {
                    log.add("ERROR: " + ex.getMessage());
                    Logger.getLogger(SyncLotsRun.class.getName()).log(Level.SEVERE, null, ex);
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
                Logger.getLogger(SyncLotsRun.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }
}
