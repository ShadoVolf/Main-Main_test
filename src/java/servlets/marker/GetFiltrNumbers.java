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
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;


/**
 *
 * @author Dima
 */
public class GetFiltrNumbers extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    
    public static Vector getNumbers_old(Vector t){
        String str=t.get(0).toString();
        int number=(Integer)t.get(1);
         Vector n =new Vector();       
         String Begin_N = null;
         String End_N = null;
        String L_Number;
        int l_n;
        try {
            Connection base;
            PreparedStatement statement;
            String sql;
            ResultSet rs;
             
             base = Connect.getConnection("mySql");
             String Type_ID=GetNomByID.getIDByNom(str);
            sql="Select * FROM Marker_Filtr where Nom_ID='"+Type_ID+"' Order by ID";
           
            statement = base.prepareStatement(sql);
           rs = statement.executeQuery();
            if (rs.last()){
            L_Number=rs.getString("End_N");  
            l_n=Integer.valueOf(L_Number);
            }   
            else {
               l_n=0; 
            }
            if (l_n+number>999){
                l_n=0;
            }
                if (l_n+1<10){
                    Begin_N="00"+String.valueOf(l_n+1);
                }
                else if (l_n+1>=10 & l_n+1<100){
                    Begin_N="0"+String.valueOf(l_n+1);
                }
                else if (l_n+1>=100){
                    Begin_N=String.valueOf(l_n+1);
                }
            if (l_n+number<10){
                End_N="00"+String.valueOf(l_n+number);
            }
            else if (l_n+number>=10 & l_n+number<100){
                End_N="0"+String.valueOf(l_n+number);
            }
            else if (l_n+number>=100){
                End_N=String.valueOf(l_n+number);
            }
            statement.close();
            base.close();
            n.addElement(Begin_N);
            n.addElement(End_N);
            
        }
        catch (SQLException ex) {
        System.err.print("Error  get Filtr Numbers");
        }
        
        
        return n;
    } 
    public static Vector getNumbers(Vector t){
    String str     = t.get(0).toString();
    int    number  = (Integer)t.get(1);
    Vector n       = new Vector();
    String Begin_N = null;
    String End_N   = null;
    String L_Number;
    int    l_n;
    int    digits  = 3; // по умолчанию, как было

    try {
        Connection base;
        PreparedStatement statement;
        String sql;
        ResultSet rs;

        base = Connect.getConnection("mySql");
        String Type_ID = GetNomByID.getIDByNom(str);

        // --- Читаем N_Digit_Count для данной номенклатуры ---
        try {
            PreparedStatement stDig = base.prepareStatement(
                "Select N_Digit_Count FROM marker_text_filtr where Nom_ID=?");
            stDig.setString(1, Type_ID);
            ResultSet rsDig = stDig.executeQuery();
            if (rsDig.first()) {
                String d = rsDig.getString("N_Digit_Count");
                if (d != null && d.length() > 0) digits = Integer.parseInt(d);
            }
            stDig.close();
        } catch (Exception ignore) { /* оставляем 3 */ }

        if (digits < 1)  digits = 1;
        if (digits > 10) digits = 10;
        int maxVal = (int)Math.pow(10, digits) - 1;

        // --- Текущее последнее значение для этой номенклатуры ---
        sql = "Select * FROM Marker_Filtr where Nom_ID='" + Type_ID + "' Order by ID";
        statement = base.prepareStatement(sql);
        rs = statement.executeQuery();
        if (rs.last()){
            L_Number = rs.getString("End_N");
            l_n = Integer.valueOf(L_Number);
        }
        else {
            l_n = 0;
        }

        // перенос через максимум для текущего числа знаков
        if (l_n + number > maxVal){
            l_n = 0;
        }

        Begin_N = padLeft(String.valueOf(l_n + 1),      digits);
        End_N   = padLeft(String.valueOf(l_n + number), digits);

        statement.close();
        base.close();

        n.addElement(Begin_N);
        n.addElement(End_N);
    }
    catch (SQLException ex) {
        System.err.print("Error  get Filtr Numbers");
    }
    return n;
}

/** Дополняет строку ведущими нулями до длины len. */
private static String padLeft(String s, int len){
    StringBuilder sb = new StringBuilder(s);
    while (sb.length() < len) sb.insert(0, '0');
    return sb.toString();
}
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        
        try {
			response.setContentType("application/x-java-serialized-object");	
			InputStream in = request.getInputStream();
			ObjectInputStream inputFromApplet = new ObjectInputStream(in);
			Vector echo = (Vector) inputFromApplet.readObject();
                        
                        Vector t =getNumbers(echo);  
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
