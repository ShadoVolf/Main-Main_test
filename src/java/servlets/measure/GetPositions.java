/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.measure;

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


/**
 *
 * @author User
 */
public class GetPositions extends HttpServlet {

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
            out.println("<title>Servlet GetPositions</title>");  
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet GetPositions at " + request.getContextPath () + "</h1>");
            out.println("</body>");
            out.println("</html>");
             */
        } finally {            
            out.close();
        }
    }
    private Vector getPositions(String spc, String machine){
         Vector pos =new Vector();
         int wheeltype=getWheelType(spc,machine);
         
   
        try {
            
            Connection base = Connect.getConnection("mySql");
            PreparedStatement statement = base.prepareStatement("Select * from `spc_main` where Name='"+spc+"'");
            ResultSet rs = statement.executeQuery(); 
            if(rs.first()){ 
            PreparedStatement statement1 = base.prepareStatement("Select * from `korpus` where KorpusIndex='"+rs.getString(8) +"'");
            ResultSet rs1 = statement1.executeQuery();
            
            int k;
            if (rs1.first()){
            if (machine.equals("Saunders 1") || machine.equals("Saunders 2")){
               
               k=rs1.getInt(7);
               int j=0;
               for (int i=0; i<k; i++){
                    if ((j+1)<10){
                     pos.addElement("00"+Integer.toString(j+1));   
                    }
                    else if(j+1>=10 & j+1<100) {
                      pos.addElement("0"+Integer.toString(j+1));  
                    }
                      else if(j+1>=100) {
                      pos.addElement(Integer.toString(j+1));  
                    }
                  if (j==wheeltype){
                      if ((j+1)<10){
                     pos.addElement("00"+Integer.toString(j+1));   
                    }
                    else if(j+1>=10 & j+1<100) {
                      pos.addElement("0"+Integer.toString(j+1));  
                    }
                      else if(j+1>=100) {
                      pos.addElement(Integer.toString(j+1));  
                    }
                    j=0;  
                  }
                  j++;
                     }
            }
            else {
                k=rs1.getInt(8);
                for (int i=0; i<k; i++){
                    
                     pos.addElement(Integer.toString(i+1));   
                  
                  
                     }
            }
            
                  
            
            statement.close();
            statement1.close();
            base.close();
            }
            }
        }
        catch (SQLException ex) {
        System.err.print("Error  get position");
        }
        
        
        return pos;
    }
    private  int getWheelType(String spc, String machine){
       
       int k = 0;
            
   
        try {
            
            Connection base = Connect.getConnection("mySql");
            String sql="Select * from `spc_main` where Name='"+spc+"'";
            PreparedStatement statement = base.prepareStatement(sql);
            ResultSet rs = statement.executeQuery(); 
            rs.first(); 
            String sql1="Select * from `korpus` where KorpusIndex='"+rs.getString(8) +"'";
            PreparedStatement statement1 = base.prepareStatement(sql1);
            ResultSet rs1 = statement1.executeQuery();
            
            rs1.first();
            if (machine.equals("Saunders 1") || machine.equals("Saunders 2")){
              
               k=rs1.getInt(7);        
            }
            else {
               k=rs1.getInt(8);
            }
            
                 
            
            statement.close();
            statement1.close();
            base.close();
        
        
        }
        catch (SQLException ex) {
        System.err.print("Error  get wheel type");
        }
        
     
     return k;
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
       try {
			response.setContentType("application/x-java-serialized-object");

			
			InputStream in = request.getInputStream();
			ObjectInputStream inputFromApplet = new ObjectInputStream(in);
			Vector echo = (Vector) inputFromApplet.readObject();
                        String spc =(String) echo.get(0);
                        String machine =(String) echo.get(1);		
                        Vector t =getPositions(spc,machine);  
                        OutputStream outstr = response.getOutputStream();
			ObjectOutputStream oos = new ObjectOutputStream(outstr);
			oos.writeObject(t);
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
