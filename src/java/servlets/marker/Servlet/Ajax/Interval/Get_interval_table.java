/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package servlets.marker.Servlet.Ajax.Interval;

import Admin.DB.Connect.Connect;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import servlets.GetMarker;


/**
 *
 * @author Dima
 */
public class Get_interval_table extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    public static Vector setData() {
        ResultSet rset;      
     Vector tableData = new Vector();
   
        try {

            Connection base =Connect.getConnection("mySql"); 
            String sql;
                sql="Select * from Marker_Interval order by ID";
        PreparedStatement statement = base.prepareStatement(sql);       
        rset = statement.executeQuery();
        
          if (rset.first()){
            Vector rowData; 
            
            int i=0;
            rset.first();
            rowData = new Vector(5);
            rowData.addElement(rset.getString("ID")); 
            rowData.addElement(rset.getString("Spc"));
            rowData.addElement(rset.getString("MSK")); 
            rowData.addElement(rset.getString("Date"));
            rowData.addElement(rset.getString("Operator"));
              tableData.addElement(rowData);
              
            while (rset.next()) {
                i++;
              rowData = new Vector(5);
            rowData.addElement(rset.getString("ID")); 
            rowData.addElement(rset.getString("Spc"));
            rowData.addElement(rset.getString("MSK")); 
            rowData.addElement(rset.getString("Date"));
            rowData.addElement(rset.getString("Operator"));
              tableData.addElement(rowData);
            }
          }
            
        } catch (SQLException ex) {
            Logger.getLogger(GetMarker.class.getName()).log(Level.SEVERE, null, ex);
        }
      
        return tableData;
  }  
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        
        try {
			response.setContentType("application/x-java-serialized-object");	
		
                        Vector t =setData();  
                        OutputStream outstr = response.getOutputStream();
			ObjectOutputStream oos = new ObjectOutputStream(outstr);
			oos.writeObject(t);
			oos.flush();
			oos.close();
                       
		} catch (IOException e) {
			
		} 
         finally {            
            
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
