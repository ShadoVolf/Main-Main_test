/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.archive;

import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import servlets.Dispatcher;

/**
 *
 * @author User
 */
public class ArchiveFiltr extends Dispatcher {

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
            out.println("<title>Servlet ArchiveFiltr</title>");  
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet ArchiveFiltr at " + request.getContextPath () + "</h1>");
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
         ServletContext ctx = getServletContext();
            request.setCharacterEncoding("Cp1251");
            String Date= request.getParameter("Date");
            String Mounth= request.getParameter("Mounth");
            String Year= request.getParameter("Year");         
            String Sort= request.getParameter("Sort");
            String Machine= request.getParameter("Machine");
            ArchiveFiltrBean tt = new ArchiveFiltrBean();
            tt.setDate(Date);
            tt.setMonth(Mounth);
            tt.setYear(Year);
            tt.setSort(Sort);
            tt.setMachine(Machine);
            tt.setPage("1");
              ctx.setAttribute("archiveFiltr", tt);
            this.forward("/WEB-INF/src/ArchiveFiles.jsp", request, response);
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
