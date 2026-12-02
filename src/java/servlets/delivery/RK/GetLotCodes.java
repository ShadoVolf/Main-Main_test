/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.delivery.RK;

import Delivery.RK.getData;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Vector;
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
public class GetLotCodes extends HttpServlet {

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
         try {
			response.setContentType("application/x-java-serialized-object");	
			InputStream in = request.getInputStream();
			ObjectInputStream inputFromApplet = new ObjectInputStream(in);
                        String echo=(String)inputFromApplet.readObject();
                        if (echo.equals("LotCodes")){
                                 ArrayList t=getData.getLotCodes();
                                 SendObject(t,response); 
                        }
                        else if (echo.equals("Lots")){
                                 ArrayList t=getData.getLots();
                                 SendObject(t,response);
                        }
                        else {
                            Vector t = new Vector();
                            t=getData.getNomForLot(echo);
                            SendObject(t,response);
                        }
                       
		} catch (IOException e) {
                    e.printStackTrace();	
		} catch (ClassNotFoundException ex) { 
            Logger.getLogger(GetLotCodes.class.getName()).log(Level.SEVERE, null, ex);
        } 
         finally {            
            
        }
    }
    private void SendObject(Object t,HttpServletResponse response){
        ObjectOutputStream oos = null;
        try {
            OutputStream outstr = response.getOutputStream();
            oos = new ObjectOutputStream(outstr);
            oos.writeObject(t);
            oos.flush();
            oos.close();
        } catch (IOException ex) {
            Logger.getLogger(GetLotCodes.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            try {
                oos.close();
            } catch (IOException ex) {
                Logger.getLogger(GetLotCodes.class.getName()).log(Level.SEVERE, null, ex);
            }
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
