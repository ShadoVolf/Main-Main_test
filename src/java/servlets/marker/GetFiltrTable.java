/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package servlets.marker;

import Admin.DB.Connect.Connect;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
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
import Login.UserClass;

/**
 *
 * @author Dima
 */
public class GetFiltrTable extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    private static ResultSet loadData(String nom) {
        ResultSet temp = null;      
     
   
        try {

            Connection base =Connect.getConnection("mySql"); 
            String sql;
            if (!nom.equals("---")){
                sql="Select * from Marker_Filtr where Nom_ID='"+nom+"' order by ID";
            }
            else {
                sql="Select * from Marker_Filtr order by ID";
            }
        PreparedStatement statement = base.prepareStatement(sql);       
        temp = statement.executeQuery();
         
        }
        catch (SQLException ex) {
     
        }
        return temp;
      
   }
  public static Vector setData(String Nomenklature) {
     String Type_ID="---";
     if (!Nomenklature.equals(Type_ID)){
      try {
          Connection base;
            PreparedStatement statement;
            String sql;
            ResultSet rs;
         
             base = Connect.getConnection("mySql");
            sql="Select * FROM Nomenklatura where Name='"+Nomenklature+"'";
            statement = base.prepareStatement(sql);
            rs = statement.executeQuery();
            
            if (rs.first()){
                Type_ID=rs.getString(1);
            }
            statement.close();
            base.close();
      }
      catch (SQLException e){
          
      }
     }
      ResultSet rset=loadData(Type_ID);
      Vector tableData = new Vector();
      
      try {
           rset.first();
           int i=0;
           int l;
           Vector rowData; 
           UserClass y = new UserClass();
         if (rset.first()){
            rset.first();
            rowData = new Vector(9);
            rowData.addElement(rset.getString("ID")); 
            rowData.addElement(GetNomByID.getNomByID(rset.getString("Nom_ID")));
            rowData.addElement(rset.getString("Dop")); 
            rowData.addElement(rset.getString("Number"));
            rowData.addElement(rset.getString("Begin_N"));
            rowData.addElement(rset.getString("End_N"));
            rowData.addElement(rset.getString("Date"));
            rowData.addElement(rset.getString("Date_R"));
            rowData.addElement(rset.getString("Operator"));
            tableData.addElement(rowData);
              
            while (rset.next()) {
                i++;
              rowData = new Vector(9);
           rowData.addElement(rset.getString("ID")); 
            rowData.addElement(GetNomByID.getNomByID(rset.getString("Nom_ID")));
            rowData.addElement(rset.getString("Dop")); 
            rowData.addElement(rset.getString("Number"));
            rowData.addElement(rset.getString("Begin_N"));
            rowData.addElement(rset.getString("End_N"));
            rowData.addElement(rset.getString("Date"));
            rowData.addElement(rset.getString("Date_R"));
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
			InputStream in = request.getInputStream();
			ObjectInputStream inputFromApplet = new ObjectInputStream(in);
			String echo = (String) inputFromApplet.readObject();  
                        Vector t =setData(echo);  
                        OutputStream outstr = response.getOutputStream();
			ObjectOutputStream oos = new ObjectOutputStream(outstr);
			oos.writeObject(t);
			oos.flush();
			oos.close();
                       
		} catch (IOException e) {
			
		} catch (ClassNotFoundException e) {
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
