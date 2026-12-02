/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package servlets;

import servlets.service.GetElementsArray;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 *
 * @author Dima
 */
public class GetAddressBook extends HttpServlet {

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
        PrintWriter out = response.getWriter();
        try {
            /* TODO output your page here. You may use following sample code. */
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Адресная книга Морион НПК-2</title>");            
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Адресная книга</h1>");
            out.println("<ul>");
            
            GetElementsArray a_Book= new GetElementsArray("mySql","пользователи");
            Vector Fields= new Vector(5);
            Fields.addElement("ID");
            Fields.addElement("Name");
            Fields.addElement("morion_email");
            Fields.addElement("Email_pass");
            Fields.addElement("FName");
            Fields.addElement("PName");
            Fields.addElement("NName");
            try {
                Vector a_book_data= a_Book.GetElementsHashMap("0", "ID", Fields, "Name");
             out.println("<table border=1 bordercolor=red>");
               out.println("<tr>");
                 out.println("<th>Login</th>"); 
                 out.println("<th>Email</th>"); 
                 out.println("<th>Фамилия</th>"); 
                 out.println("<th>Имя</th>");
               out.println("</tr>");
                 for (int i=0; i<a_book_data.size();i++){
                out.println("<tr>");   
                 HashMap temp;
                 temp=(HashMap)a_book_data.get(i);
                 out.println("<td>"+temp.get("Name").toString()+"</td>");
                 out.println("<td>"+temp.get("morion_email").toString()+"</td>");
                 out.println("<td>"+temp.get("FName").toString()+"</td>");
                 out.println("<td>"+temp.get("NName").toString()+"</td>");
                 out.println("</tr>");
                 }
            } catch (SQLException ex) {
                Logger.getLogger(GetAddressBook.class.getName()).log(Level.SEVERE, null, ex);
            }
            out.println("</ul>");
            out.println("</body>");
            out.println("</html>");
        } finally {
            out.close();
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
