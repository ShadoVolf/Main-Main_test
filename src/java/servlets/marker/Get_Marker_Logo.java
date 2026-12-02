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
import java.sql.Blob;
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
 * @author Dima
 */
public class Get_Marker_Logo extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    private byte[] getLogoFile(Vector vec){
        String laser=vec.get(0).toString();
        int lasern=Integer.parseInt(laser);
        Vector temp= (Vector) vec.get(2);
        String str=temp.get(0).toString();
        String logo_id = null;
        byte[] buffer = null;
        try {
            Connection base;
            PreparedStatement statement;
            String sql;
            ResultSet rs;
            String Id=GetNomByID.getIDByNom(str);
             base = Connect.getConnection("mySql");
              sql="Select * FROM Nomenklatura where ID='"+Id+"'";
            statement = base.prepareStatement(sql);
            rs = statement.executeQuery();
            String korpus_id = null;
            if (rs.first()){
                
                    korpus_id=rs.getString("Korpus");
              
                
            }
            rs.close();
            statement.close();
             
             
            sql="Select * FROM Marker_regime_Filtr where ID='"+korpus_id+"'";
            statement = base.prepareStatement(sql);
            rs = statement.executeQuery();
            
            if (rs.first()){
                if (lasern<3){
                    logo_id=rs.getString("Logo_Laser1");
                }
                else{
                   logo_id=rs.getString("Logo_Laser2"); 
                }
                
            }
            rs.close();
            statement.close();
            sql="Select * FROM Marker_Logo where ID='"+logo_id+"'";
            statement = base.prepareStatement(sql);
            rs = statement.executeQuery();
            if (rs.first()){
               Blob tt;
               tt=rs.getBlob("Logo");
               buffer=tt.getBytes(1, (int) tt.length());
               
               
            }
            
            base.close();
           //int length =buffer.length-LastPos;
           //buffer1= new byte[length];
           //System.arraycopy(buffer, LastPos, buffer1, 0, length);
        
        } catch (SQLException ex) {
            System.err.print("Error  get Logo");
        }
        
        
        return buffer;
    }
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        
         try {
			response.setContentType("application/x-java-serialized-object");	
			InputStream in = request.getInputStream();
			ObjectInputStream inputFromApplet = new ObjectInputStream(in);
			Vector echo = (Vector) inputFromApplet.readObject();
                   
                         byte[] t =getLogoFile(echo);  
        
                         Vector temp = new Vector();
                         temp.addElement(t);
                         temp.addElement(t.length);
                        OutputStream outstr = response.getOutputStream();
			ObjectOutputStream oos = new ObjectOutputStream(outstr);
			oos.writeObject(temp);
			oos.flush();
			oos.close(); 
                       
		} catch (IOException e) {
                    e.printStackTrace();
			
		} catch (ClassNotFoundException e) {
                    e.printStackTrace();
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
