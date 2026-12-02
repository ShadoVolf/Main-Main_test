/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.marker;

import Admin.DB.Connect.Connect;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import servlets.psijournal.GetMSKRQ;

/**
 *
 * @author User
 */
public class GetMskReal extends HttpServlet {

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
            out.println("<title>Servlet GetMskReal</title>");  
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet GetMskReal at " + request.getContextPath () + "</h1>");
            out.println("</body>");
            out.println("</html>");
             */
        } finally {            
            out.close();
        }
    }
    private String getMskReal(String msk){
        String temp = null;
            
   
        try {
          
            Connection base = Connect.getConnection("MSSql");
            String mskSql="Select * from МСК  where мск='"+msk+"'";
            PreparedStatement mskStatement = base.prepareStatement(mskSql);
            ResultSet mskResult =mskStatement.executeQuery();
            mskResult.next();
            temp=mskResult.getString("мскРеал");
            base.close();
        }  
            catch (SQLException ex) {
        System.err.print("Error  get msk real");
        
        }
     return temp;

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
        response.setContentType("text/html;charset=UTF-8");  
      String type=request.getParameter("Spc");
      PrintWriter out = response.getWriter();
        GetMSKRQ g = new GetMSKRQ();
        Vector spc=g.Get(type);
        String spcout="";
        for (int i=0;i<spc.size();i++){
            Vector temp =(Vector) spc.get(i);
            spcout=spcout+temp.get(0).toString()+"|"+temp.get(1).toString()+"|";
        }
        String suba1=spcout.substring(0,spcout.length()-1);
        try {
           
            out.print(suba1);
             
        } finally {            
            out.close();
        }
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
        try {
			response.setContentType("application/x-java-serialized-object");

			
			InputStream in = request.getInputStream();
			ObjectInputStream inputFromApplet = new ObjectInputStream(in);
			String echo = (String) inputFromApplet.readObject();
                        String mskR =getMskReal(echo);  
                        OutputStream outstr = response.getOutputStream();
			ObjectOutputStream oos = new ObjectOutputStream(outstr);
			oos.writeObject(mskR);
			oos.flush();
			oos.close();
                       
		} catch (Exception e) {
			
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
