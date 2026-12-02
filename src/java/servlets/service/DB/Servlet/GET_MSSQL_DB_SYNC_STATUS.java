/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.service.DB.Servlet;

import Admin.DB.Read.GetElementsArray;
import Admin.DB.Sync.MSSQL.SyncLots;
import Admin.Servers.Servers;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 *
 * @author dima
 */
public class GET_MSSQL_DB_SYNC_STATUS extends HttpServlet {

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
            out.println("<title>Статус синхронизации таблиц MSSQL</title>");            
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Статус синхронизации таблиц MSSQL</h1>");
            Servers sr = new Servers();
            HashMap serv=sr.getMYSQLServers();
            HashMap ControlServer=(HashMap)serv.get("Control");
            HashMap Control=(HashMap)ControlServer.get("Server");
            GetElementsArray t = new GetElementsArray("mySql","synctablesrq",Control);
            ArrayList Tables= t.GetArray(null, null,0, 0);
            ArrayList MSTables= new ArrayList();
            SyncLots lot = new SyncLots("msk_rk");
            for (Object table:Tables){
                HashMap currentTable=lot.getTablesSyncOptions(((HashMap)table).get("Name").toString());
                MSTables.add(currentTable);
            }
             out.println("<h2>Сервера</h2>");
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
                HashMap main=(HashMap)serv.get("Main");
                HashMap MainName=(HashMap)main.get("Server");
                    out.println("<td>"+"Основной"+"</td>");
                    out.println("<td>"+MainName.get("IP").toString()+"</td>");
                    out.println("<td>"+MainName.get("Port").toString()+"</td>");
                    out.println("<td>"+main.get("ReadTime").toString()+"</td>");
                    out.println("<td>"+main.get("WriteTime").toString()+"</td>");
                out.println("</tr>");
                 out.println("<tr>");
                HashMap control=(HashMap)serv.get("Control");
                HashMap ControlName=(HashMap)control.get("Server");
                    out.println("<td>"+"Контрольный"+"</td>");
                    out.println("<td>"+ControlName.get("IP").toString()+"</td>");
                    out.println("<td>"+ControlName.get("Port").toString()+"</td>");
                    out.println("<td>"+control.get("ReadTime").toString()+"</td>");
                    out.println("<td>"+control.get("WriteTime").toString()+"</td>");
                out.println("</tr>");
               out.println("<tr>");
                ArrayList mssqlServer=Servers.listServers("MSSql");
                HashMap MSSQL = (HashMap)mssqlServer.get(0);
                HashMap Mssqltest=sr.testMSSQLServer(MSSQL);
                    out.println("<td>"+"MSSQL"+"</td>");
                    out.println("<td>"+MSSQL.get("IP").toString()+"</td>");
                    out.println("<td>"+MSSQL.get("Port").toString()+"</td>");
                    out.println("<td>"+Mssqltest.get("ReadTime").toString()+"</td>");
                    out.println("<td>"+Mssqltest.get("WriteTime").toString()+"</td>");
                out.println("</tr>");
               
            out.println("</table>"); 
            
             out.println("<h2>Состояние таблиц</h2>");
            

            
            out.println("<table>"); 
                out.println("<thead>");
                    out.println("<tr>");
                        out.println("<th style=\"background-color: yellow\">"+"Таблица"+"</th>");
                        out.println("<th style=\"background-color: yellow\">"+"Синхронизация"+"</th>");
                        out.println("<th style=\"background-color: yellow\">"+"Время синхронизации"+"</th>");
                        out.println("<th style=\"background-color: yellow\">"+"Статус синхронизации"+"</th>");
                        out.println("<th style=\"background-color: yellow\">"+"Длительность синхронизации"+"</th>");
                        out.println("<th style=\"background-color: yellow\">"+"Последнее обновление"+"</th>");
                     out.println("</tr>");           
                 out.println("</thead>");
                out.println("<tbody>");
                          for (Object Rec:MSTables){
                              HashMap tempData=(HashMap)Rec;
                                out.println("<tr>");
                                    out.println("<td>"+tempData.get("Name").toString()+"</td>");

                                    String Sync="";
                                    if (tempData.get("Status").toString().equals("Run")){
                                        Sync="Включена";
                                    out.println("<td style=\"background-color: green\">"+Sync+"</td>");
                                    }
                                    else {
                                        Sync="Отключена";
                                    out.println("<td style=\"background-color: red\">"+Sync+"</td>");
                                    }
                                   out.println("<td>"+tempData.get("Timer").toString()+"</td>");
                                   out.println("<td>"+tempData.get("Sync_Status").toString()+"</td>");
                                   out.println("<td>"+tempData.get("Duration").toString()+"</td>");
                                   out.println("<td>"+tempData.get("LastSync").toString()+"</td>");
                                   
                                out.println("</tr>");

                          }

                out.println("</tbody>");
                
   
      
            out.println("</table>");         
            
            
            
            out.println("</body>");
            out.println("</html>");
        } catch (SQLException ex) {
            Logger.getLogger(GET_MSSQL_DB_SYNC_STATUS.class.getName()).log(Level.SEVERE, null, ex);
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
