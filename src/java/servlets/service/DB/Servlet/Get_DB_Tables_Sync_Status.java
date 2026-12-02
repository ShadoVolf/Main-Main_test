/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.service.DB.Servlet;

import Admin.DB.BDService;
import Admin.DB.Sync.DB_Sync;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 *
 * @author dima
 */
public class Get_DB_Tables_Sync_Status extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            /* TODO output your page here. You may use following sample code. */
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Статус синхронизации</title>");            
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Результаты проверки состояния сихронизации</h1>");
            DB_Sync DB = new DB_Sync(false);
            BDService bd= new BDService("mySql");
            DB.run();
            out.println("<h2>Сервера mySQL</h2>");
            HashMap Serv=DB.getServers();
   out.println("<style>");         
             out.println("table {\n" +
"      border-collapse: collapse;\n" +
"      border: 2px solid rgb(200,200,200);\n" +
"      letter-spacing: 1px;\n" +
"      font-size: 0.8rem;\n" +
"    }");
          out.println("td, th {\n" +
"      border: 1px solid rgb(190,190,190);\n" +
"      padding: 10px 20px;\n" +
"    }");
        out.println("td {\n" +
"      text-align: center;\n" +
"    }");  
    out.println("</style>");       
          
            out.println("<table>");
                out.println("<tr>");
                    out.println("<th style=\"background-color: yellow\">"+"Сервер"+"</th>");
                    out.println("<th style=\"background-color: yellow\">"+"IP"+"</th>");
                    out.println("<th style=\"background-color: yellow\">"+"Port"+"</th>");
                    out.println("<th style=\"background-color: yellow\">"+"Время чтения, мс"+"</th>");
                    out.println("<th style=\"background-color: yellow\">"+"Время записи, мс"+"</th>");
                out.println("</tr>");
                out.println("<tr>");
                HashMap main=(HashMap)Serv.get("Main");
                HashMap MainName=(HashMap)main.get("Server");
                    out.println("<td>"+"Основной"+"</td>");
                    out.println("<td>"+MainName.get("IP").toString()+"</td>");
                    out.println("<td>"+MainName.get("Port").toString()+"</td>");
                    out.println("<td>"+main.get("ReadTime").toString()+"</td>");
                    out.println("<td>"+main.get("WriteTime").toString()+"</td>");
                out.println("</tr>");
                 out.println("<tr>");
                HashMap control=(HashMap)Serv.get("Control");
                HashMap ControlName=(HashMap)control.get("Server");
                    out.println("<td>"+"Контрольный"+"</td>");
                    out.println("<td>"+ControlName.get("IP").toString()+"</td>");
                    out.println("<td>"+ControlName.get("Port").toString()+"</td>");
                    out.println("<td>"+control.get("ReadTime").toString()+"</td>");
                    out.println("<td>"+control.get("WriteTime").toString()+"</td>");
                out.println("</tr>");
                ArrayList slaveser=(ArrayList)Serv.get("Slave");
                for (Object Rec:slaveser){
                     out.println("<tr>");
                     HashMap slave=(HashMap)Rec;
                     HashMap SlaveName=(HashMap)slave.get("Server");
                    out.println("<td>"+"Дополнительный"+"</td>");
                    out.println("<td>"+SlaveName.get("IP").toString()+"</td>");
                    out.println("<td>"+SlaveName.get("Port").toString()+"</td>");
                    out.println("<td>"+slave.get("ReadTime").toString()+"</td>");
                    out.println("<td>"+slave.get("WriteTime").toString()+"</td>");
                out.println("</tr>");
                }
            out.println("</table>"); 
            out.println("<h2>Состояние серверов</h2>");
            
            ArrayList ServersOptions=DB.getServersOptions();
             out.println("<table>");
                out.println("<tr>");
                    out.println("<th style=\"background-color: yellow\">"+"Сервер"+"</th>");
                    out.println("<th style=\"background-color: yellow\">"+"Синхронизация"+"</th>");
                    out.println("<th style=\"background-color: yellow\">"+"Статус"+"</th>");
                    out.println("<th style=\"background-color: yellow\">"+"Таймер"+"</th>");
                    out.println("<th style=\"background-color: yellow\">"+"Время начала"+"</th>");
                    out.println("<th style=\"background-color: yellow\">"+"Дата синхронизации"+"</th>");
                    out.println("<th style=\"background-color: yellow\">"+"Длительность"+"</th>");
                out.println("</tr>");
                for(Object Option:ServersOptions){
                    HashMap temp=(HashMap)Option;
                     out.println("<tr>");
                    out.println("<td>"+temp.get("IP").toString()+"</td>");
                    if (temp.get("Sync").toString().equals("Run")){
                          out.println("<td style=\"background-color: green\">"+"Запущена"+"</td>");
                          }
                     else {
                          out.println("<td style=\"background-color: red\">"+"Остановлена"+"</td>");
                           }
                    if(temp.get("Sync_Status")!=null){
                        if (temp.get("Sync_Status").toString().equals("100")){
                          out.println("<td style=\"background-color: green\">"+temp.get("Sync_Status").toString()+"</td>"); 
                         }
                        else {
                         out.println("<td style=\"background-color: red\">"+temp.get("Sync_Status").toString()+"</td>");    
                        }
                    }
                        else {
                            out.println("<td style=\"background-color: red\">"+"Ошибка"+"</td>");    
                                }
                    if (temp.get("Sync_Timer")!=null){
                      out.println("<td>"+temp.get("Sync_Timer").toString()+"</td>");   
                    }
                    if (temp.get("Start_Time")!=null){
                      out.println("<td>"+temp.get("Start_Time").toString()+"</td>");   
                    }
                    if (temp.get("Last_Sync_Time")!=null){
                      out.println("<td>"+temp.get("Last_Sync_Time").toString()+"</td>");   
                    }
                     if (temp.get("Sync_Time")!=null){
                      out.println("<td>"+temp.get("Sync_Time").toString()+"</td>");   
                    }
                    out.println("</tr>"); 
                }
           out.println("</table>");  
            
            out.println("<h2>Состояние таблиц</h2>");
            
            ArrayList TableData=DB.getTablesSync();
            
            out.println("<table>"); 
                out.println("<thead>");
                    out.println("<tr>");
                        out.println("<th style=\"background-color: yellow\" rowspan=\"2\">"+"Таблица"+"</th>");
                        out.println("<th style=\"background-color: yellow\" rowspan=\"2\">"+"Синхронизация"+"</th>");
                        out.println("<th style=\"background-color: yellow\" rowspan=\"2\">"+"Тип синхронизации"+"</th>");
                        out.println("<th style=\"background-color: yellow\" rowspan=\"2\">"+"Размер"+"</th>");
                        out.println("<th style=\"background-color: yellow\" rowspan=\"2\">"+"Последнее обновление"+"</th>");
                         for (Object ServerData:slaveser){
                             HashMap slave=(HashMap)ServerData;
                             HashMap SlaveName=(HashMap)slave.get("Server");
                            out.println("<th style=\"background-color: yellow\" colspan=\"3\">"+SlaveName.get("IP").toString()+"</th>");
                         }
                     out.println("</tr>");
                     out.println("<tr>");
                        for (Object ServerData:slaveser){
                             HashMap slave=(HashMap)ServerData;
                            
                            out.println("<th style=\"background-color: green\">"+"Статус"+"</th>");
                            out.println("<th style=\"background-color: green\">"+"Длительность"+"</th>");
                            out.println("<th style=\"background-color: green\">"+"Время"+"</th>");
                         }             
                      out.println("</tr>");
                     
                 out.println("</thead>");
                out.println("<tbody>");
                          for (Object Rec:TableData){
                              HashMap tempData=(HashMap)Rec;
                                out.println("<tr>");
                                    out.println("<td>"+tempData.get("Table_Name").toString()+"</td>");

                                    String Sync="";
                                    if (tempData.get("Sync").toString().equals("1")){
                                        Sync="Включена";
                                    out.println("<td style=\"background-color: green\">"+Sync+"</td>");
                                    }
                                    else {
                                        Sync="Отключена";
                                    out.println("<td style=\"background-color: red\">"+Sync+"</td>");
                                    }
                                   out.println("<td>"+tempData.get("SyncType").toString()+"</td>");
                                   out.println("<td>"+tempData.get("Row_Count").toString()+"</td>");
                                   out.println("<td>"+tempData.get("Update_Time").toString()+"</td>");
                                   for (Object ServerData:slaveser){
                                      HashMap slave=(HashMap)ServerData;
                                       HashMap SlaveName=(HashMap)slave.get("Server");
                                       String serverN=bd.getSlaveServerN(tempData,SlaveName);
                                       
                                       out.println("<td>"+tempData.get("Server"+serverN+"_Sync_Status").toString()+"</td>");
                                       if (tempData.get("Server"+serverN+"_Sync_Time")!=null){
                                       out.println("<td>"+tempData.get("Server"+serverN+"_Sync_Time").toString()+"</td>");
                                       }
                                       else {
                                         out.println("<td>"+"---"+"</td>");  
                                       }
                                       if (tempData.get("Server"+serverN+"_Last_Sync_Time")!=null){
                                           out.println("<td>"+tempData.get("Server"+serverN+"_Last_Sync_Time").toString()+"</td>");
                                       }
                                       else {
                                          out.println("<td>"+"---"+"</td>"); 
                                       }
                                   }       
                                out.println("</tr>");

                          }

                out.println("</tbody>");
                
   
      
            out.println("</table>");         
            
            
            
            out.println("</body>");
            out.println("</html>");
        }
    }

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /**
     * Handles the HTTP <code>GET</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * Handles the HTTP <code>POST</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * Returns a short description of the servlet.
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
