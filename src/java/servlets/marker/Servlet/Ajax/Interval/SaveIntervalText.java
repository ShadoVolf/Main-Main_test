/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package servlets.marker.Servlet.Ajax.Interval;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.sql.SQLException;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import marker.Interval.IntervalType;
import servlets.service.SaveIntoBase;

/**
 *
 * @author Dima
 */
public class SaveIntervalText extends HttpServlet {

    
    private boolean  setText (Vector echo){
        Vector Fields= new Vector();
        Vector Values = new Vector();
        String Measure_ID=(String) echo.get(0);
        String Operator=(String) echo.get(1);
        String Machine =(String)echo.get(2);
        String data=(String)echo.get(3);
        IntervalType it = new IntervalType(Measure_ID);
        SaveIntoBase t = new SaveIntoBase("mySql","Marker_Interval");
        boolean ff=false;
        try {
            String Msk=it.getMskByID();
            String Spc = it.getSpcByID();
            String Spc_ID=it.getSpcIDByCOde();
            Fields.add("Msk");
            Fields.add("Measure_ID");
            Fields.add("Spc_ID");
            Fields.add("Date");
            Fields.add("Operator");
            Fields.add("Machine");
            Fields.add("Spc");
            Values.add(Msk);
            Values.add(Measure_ID);
            Values.add(Spc_ID);
            Values.add(data);
            Values.add(Operator);
            Values.add(Machine);
            Values.add(Spc);
             ff=t.insert(Fields, Values);
        } catch (SQLException ex) {
            Logger.getLogger(SaveIntervalText.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        return ff;
        
    }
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
			Vector echo = (Vector) inputFromApplet.readObject();
                        
                        boolean t =setText(echo);  
                        String msg;
                        if (t) {
                            msg="Success";
                        }
                        else {
                            msg="Failed";
                        }
                        OutputStream outstr = response.getOutputStream();
			ObjectOutputStream oos = new ObjectOutputStream(outstr);
			oos.writeObject(msg);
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
