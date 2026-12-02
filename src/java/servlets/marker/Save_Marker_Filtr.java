/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package servlets.marker;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import servlets.service.SaveIntoBase;


/**
 *
 * @author Dima
 */
public class Save_Marker_Filtr extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    private String Save_Data(Vector temp){
        String result="False";
        String Nom_ID=GetNomByID.getIDByNom(temp.get(0).toString());
        Date currentDate = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd.YY");
        Vector data = new Vector();
        data.addElement(Nom_ID);
        data.addElement(temp.get(1).toString());//Number
        String beginN=temp.get(2).toString();
         if (beginN.length()<3){
            beginN="0"+beginN;
        }
        else if (beginN.length()<2){
          beginN="00"+beginN;  
        }
        data.addElement(beginN);//Begin_N
        String endN=temp.get(3).toString();
        if (endN.length()<3){
            endN="0"+endN;
        }
        else if (endN.length()<2){
          endN="00"+endN;  
        }
        
        data.addElement(endN);//End_N
        data.addElement(temp.get(4).toString());//Operator
        data.addElement(dateFormat.format(currentDate));
        data.addElement(temp.get(5).toString());
        data.addElement(currentDate.toString());
        data.addElement(temp.get(6).toString());
        Vector Fields = new Vector();
        Fields.addElement("Nom_ID");
        Fields.addElement("Number");
        Fields.addElement("Begin_N");
        Fields.addElement("End_N");
        Fields.addElement("Operator");
        Fields.addElement("Date");
        Fields.addElement("Machine");
        Fields.addElement("Date_R");
        Fields.addElement("Dop");
        SaveIntoBase t = new SaveIntoBase("mySql","Marker_Filtr");
        try {
            if (t.insert(Fields,data)){
               result="True";      
            }
        } catch (SQLException ex) {
            Logger.getLogger(Save_Marker_Filtr.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        return result;
    }
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        try {
			response.setContentType("application/x-java-serialized-object");	
			InputStream in = request.getInputStream();
			ObjectInputStream inputFromApplet = new ObjectInputStream(in);
			Vector echo = (Vector) inputFromApplet.readObject();
                        
                        String result=Save_Data(echo);  
                        OutputStream outstr = response.getOutputStream();
			ObjectOutputStream oos = new ObjectOutputStream(outstr);
			oos.writeObject(result);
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
