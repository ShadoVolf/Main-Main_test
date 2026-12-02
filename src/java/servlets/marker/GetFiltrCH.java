/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package servlets.marker;

import Admin.DB.Connect.Connect;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.OutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;
import javax.imageio.ImageIO;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;


/**
 *
 * @author Dima
 */
public class GetFiltrCH extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    
    private BufferedImage getFiltrCH(Vector type) {
              
         BufferedImage image = null;
         try {
            Connection base;
            PreparedStatement statement,st;
            String sql;
            ResultSet rs,rs1;
         
             base = Connect.getConnection("mySql");
            sql="Select `"+type.get(1).toString()+"` FROM Nomenklatura where Name='"+type.get(0).toString()+"'";
            statement = base.prepareStatement(sql);
            rs = statement.executeQuery();
            if (rs.first()){
                String N_ID=rs.getString(type.get(1).toString());
                String sql1="Select ID,Bin from Marker_Filtr_View where `ID`='"+N_ID+"'";
                st=base.prepareStatement(sql1);
                rs1=st.executeQuery();
                if (rs1.first()){
                 image=ImageIO.read(rs1.getBlob("Bin").getBinaryStream());   
                }
                st.close();
            }
             
            statement.close();
            base.close();
        
        
        }
        catch (IOException ex) {
        System.err.print("Error  get image");
        } catch (SQLException ex) {
            System.err.print("Error  get Image");
        }
        
        
        return image;
    } 
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
       try {
			response.setContentType("application/x-java-serialized-object");	
			InputStream in = request.getInputStream();
			ObjectInputStream inputFromApplet = new ObjectInputStream(in);
			Vector echo = (Vector) inputFromApplet.readObject();
                        
                         BufferedImage t =getFiltrCH(echo);  
                        response.setContentType("image/jpeg");
                         
                        OutputStream outstr = response.getOutputStream();
                        ImageIO.write(t, "jpg", outstr);
                        outstr.flush();
                        outstr.close();
                       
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
