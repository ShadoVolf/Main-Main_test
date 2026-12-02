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
import java.util.HashMap;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import marker.Interval.IntervalType;




/**
 *
 * @author Dima
 */
@WebServlet(name = "GetIntevalText", urlPatterns = {"/GetIntevalText"})
public class GetIntevalText extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    
   /* private Vector getText(Vector temp){
        Vector textVector = new Vector();
       
            String Measure_ID=(String)temp.get(1);
            String ID=(String) temp.get(0);
            IntervalType it = new IntervalType(Measure_ID);
            Vector options=it.getOptions(Measure_ID);
            String Inteval_Type=it.getIntervalType();
            String text;         
           String code;
           if (Inteval_Type.equals("0")){
              code=it.getCode();
           }
           else {
               String ff=temp.get(2).toString();
               float ff1=Float.valueOf(ff);
               float ff2=Math.round(ff1*10);
               ff2=ff2/10;
               code=String.valueOf(ff2);
           }
         
            if (ID.equals("1")){
                text="Scale "+options.get(0).toString()+","+options.get(1).toString();
                textVector.addElement(text);
                text="Speed "+options.get(4).toString();
                textVector.add(text);
                text="Freq "+options.get(3).toString();
                textVector.add(text);
                text="Power "+options.get(2).toString();
                textVector.add(text);
                  Vector GetFontString = FontString.GetFontString(Integer.valueOf(ID), options.get(8).toString());
                 for (Object GetFontString1 : GetFontString) {
                  textVector.addElement(GetFontString1);
                          }
                text="text "+code;
                textVector.add(text);
             
            }
            else if (ID.equals("2")){
                 text="velocity "+options.get(6).toString();
                textVector.add(text);
                text="freq "+options.get(7).toString();
                textVector.add(text);
                text="lamp  "+options.get(5).toString();
                textVector.add(text);
                  Vector GetFontString = FontString.GetFontString(Integer.valueOf(ID), options.get(8).toString());
                 for (Object GetFontString1 : GetFontString) {
                  textVector.addElement(GetFontString1);
                          }
                text="ttstring \""+code+"\""; 
                 textVector.add(text);
                
            }
 
        return textVector;
        
    }
    */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        
         try {
			response.setContentType("application/x-java-serialized-object");	
			InputStream in = request.getInputStream();
			ObjectInputStream inputFromApplet = new ObjectInputStream(in);
			HashMap echo = (HashMap) inputFromApplet.readObject();
                        String Measure_ID=echo.get("").toString();
                        List t =IntervalType.getText(echo);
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
