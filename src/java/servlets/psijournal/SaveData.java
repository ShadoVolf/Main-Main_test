/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.psijournal;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import servlets.Dispatcher;
import servlets.service.SaveIntoBase;
import Login.User;

/**
 *
 * @author User
 */
public class SaveData extends Dispatcher {

    /** 
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code> methods.
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        try {
            /* TODO output your page here
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Servlet SaveData</title>");  
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet SaveData at " + request.getContextPath () + "</h1>");
            out.println("</body>");
            out.println("</html>");
             */
        } finally {            
            out.close();
        }
    }

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /** 
     * Handles the HTTP <code>GET</code> method.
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
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
             request.setCharacterEncoding("Cp1251");
        if (request.getParameter("Send")!=null){
            Vector Values= new Vector();
            Vector Fields= new Vector();
               Fields.addElement("Msk");
               Fields.addElement("Spc");
               Fields.addElement("alln");
               Fields.addElement("Good");
               Fields.addElement("Bad");
               Fields.addElement("Dater");
               Fields.addElement("Operator");
               Fields.addElement("yearrr");
               Fields.addElement("mounth");
               Fields.addElement("Per");
               Fields.addElement("Machine");
               String DataType=request.getParameter("DataType");
               String Spc;
               String Msk;
               String All;
               String Good;
               String Machine;
               String Operation;
               if (DataType.equals("Normal")){
                Spc = request.getParameter("Spc");
                Msk = request.getParameter("Msk");
                All = request.getParameter("All");
                Good = request.getParameter("Good");
               Machine=request.getParameter("Machine");
               Operation=request.getParameter("Operation");
               }
               else {
                 Spc = request.getParameter("SpcBarCodeValue");
                Msk = request.getParameter("MSKBarCodeValue");
                All = request.getParameter("AllBarCode");
                Good = request.getParameter("GoodBarCode");
               Machine=request.getParameter("MachineBarCode"); 
               Operation=request.getParameter("OperationBarCode");
                   
               }
               
               Values.addElement(Msk);
               Values.addElement(Spc);
               Values.addElement(All);
               Values.addElement(Good);
               String Bad=String.valueOf(Integer.parseInt(All)-Integer.parseInt(Good));
               Values.addElement(Bad);
               
               Date currentDate = new Date();
               SimpleDateFormat dateFormat = null;
               dateFormat = new SimpleDateFormat("dd.MM.yyyy");
               String Datef=dateFormat.format(currentDate);
               Values.addElement(Datef);
               HttpSession session = request.getSession();
               User user =(User)session.getAttribute("loginuser");
               Values.addElement(user.getUserID());
               SimpleDateFormat dateformaty= new SimpleDateFormat("yyyy");
               String year =dateformaty.format(currentDate);
               Values.addElement(year);
               SimpleDateFormat dateformatm= new SimpleDateFormat("MM");
               String mounth =dateformatm.format(currentDate);
               Values.addElement(mounth);
               float g=Integer.parseInt(Good);
               float a=Integer.parseInt(All);
               float per=(g/a)*100;
               String Per=String.valueOf(per);
               Values.addElement(Per);
               Values.addElement(Machine);
               for (int i=0; i<14;i++){
                   String temp=request.getParameter("N"+(i+1));
                   String temp1=request.getParameter("Count"+(i+1));
                   if (temp!=null & !temp1.isEmpty()){
                     Values.addElement(temp);
                     Values.addElement(temp1);
                     Fields.addElement("N"+(i+1));
                   Fields.addElement("Count"+(i+1));
                   }
               }
               SaveIntoBase saveData = new SaveIntoBase("mySql","psi_journal");
               
               
               boolean res = false;
            try {
                res = saveData.insert(Fields, Values);
            } catch (SQLException ex) {
                Logger.getLogger(SaveData.class.getName()).log(Level.SEVERE, null, ex);
            }
               if (res) {
            this.forward("/WEB-INF/src/Journal.jsp", request, response);
        } else {
            this.forward("/WEB-INF/src/errorSave.jsp", request, response);
        }
        } else if (request.getParameter("cancel")!=null){
               this.forward("/WEB-INF/src/Journal.jsp", request, response);
    }
    }

    /** 
     * Returns a short description of the servlet.
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>
}
