/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets;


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
import java.sql.Statement;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Vector;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import servlets.service.LogError;


/**
 *
 * @author User
 */
public class SetMarker extends HttpServlet {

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
            out.println("<title>Servlet SetMarker</title>");  
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet SetMarker at " + request.getContextPath () + "</h1>");
            out.println("</body>");
            out.println("</html>");
             */
        } finally {            
            out.close();
        }
    }
     private static boolean isMarker(MarkerData m){
        boolean t =false;
            
   
        try {
           
            Connection base = Connect.getConnection("mySql");
            PreparedStatement statement = base.prepareStatement("Select Count(*) from `marker` where MSK='"+m.Msk+"'");
            ResultSet rs = statement.executeQuery();
            rs.first();
            if (rs.getInt(1)>0){
            t=true;
            }
            else {
                t=false;
            }
          
          
            statement.close();
            base.close();
        
        
        }
        catch (SQLException ex) {
        System.err.print("Error  is Marker");
        }
        
        
        return t;
     
     
 }

    public static void setMarker(MarkerData m){
        
             
   
        try {
           
            Connection base = Connect.getConnection("mySql");
            Statement st = base.createStatement();
            String sql;
            if(isMarker(m)){
               sql= "Update `marker` set `MSK`='"+m.Msk+"', `Type`='"+m.Serial+"', `Text`='"+m.text+"', `Begin`='"+
                       m.BeginN+"', `End`='"+m.EndN+"', `Number`='"+String.valueOf(m.N)+"', `Name`='"+m.spc+"', `Date`='"+
                       m.Date+"', `SerialF`='"+m.SerialF+"', `оператор`='"+m.Operator+"', `Time`='"+m.Time+"', `Year`='"+
                       m.Year+"', `Day`='"+m.day+"', `Month`='"+m.Month+"', `Note`='"+m.Note+"', `MskKod`='"+m.MskKod+"', `NomKod`='"+m.NomKod+
                       "', `Machine_Type`='"+m.Machine_Type+
                       "' where MSK='"+m.Msk+"'";
            
            }
            else{
            sql= "INSERT INTO `marker` (MSK,Type,Text,Begin,End,Number,Name,Date,SerialF,оператор,Time,Year,Day,Month,Note,MskKod,NomKod,Machine_Type) VALUES ('"
                    +m.Msk+"','"+m.Serial+"','"+m.text+"','"+m.BeginN+"','"+
                    m.EndN+"','"+String.valueOf(m.N) +"','"+m.spc+"','"+m.Date+"','"+m.SerialF+"','"+m.Operator+"','"+m.Time+
                    "','"+m.Year+"','"+m.day+"','"+m.Month+"','"+m.Note+"','"+m.MskKod+"','"+m.NomKod+"','"+m.Machine_Type+"')";
            }
            st.executeUpdate(sql);
            st.close();
          
            base.close();
        
        
        }
        catch (SQLException ex) {
            
        System.err.print("Error  set Marker");
        }

    }
     public static void setMarkerRQ(MarkerData m){

            try (Connection base = Connect.getConnection("MSSql")) {
                String sql;
                try (Statement st = base.createStatement()) {
                    sql="Update [МСК] WITH (UPDLOCK, ROWLOCK) set [НомераРК]='"+m.BeginN+"..."+m.EndN+"' where [мскРеал]='"+m.Msk+"'";
                    st.executeUpdate("BEGIN TRANSACTION");
                    st.executeUpdate(sql);
                    st.executeUpdate("COMMIT TRANSACTION");
                    
                }
            }

        catch (SQLException ex) {
            LogError log = new LogError();
            log.ErrorLog("Ошибка записи в MSSQL "+m.Msk);
        System.err.print("Error  set Marker");
        }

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
                        MarkerData t = new MarkerData();
                        t.N=Integer.parseInt(echo.get(0).toString());
                        t.Msk=echo.get(1).toString();
                        t.BeginN=echo.get(2).toString();
                        t.EndN=echo.get(3).toString();
                        t.Serial=echo.get(4).toString();
                        t.SerialF=echo.get(5).toString();
                        t.Operator=echo.get(6).toString();
                        t.spc=echo.get(7).toString();
                        t.text=echo.get(8).toString();
                        t.Note=echo.get(10).toString();
                        t.MskKod=echo.get(11).toString();
                        t.NomKod=echo.get(12).toString();
                        t.Machine_Type=echo.get(13).toString();
                        //t.Date=echo.get(9).toString();
                        Locale en = new Locale("en");
                        DateFormat sdf = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT, en);
                        Date date = new Date();
                        t.Date=sdf.format(date);
                        SimpleDateFormat sdf1=null;
                        sdf1=new SimpleDateFormat("HH:mm:ss");
                        t.Time=sdf1.format(date);
                        SimpleDateFormat sdf2= new SimpleDateFormat("YYYY");
                        t.Year=sdf2.format(date);
                        SimpleDateFormat sdf3 = new SimpleDateFormat("MM");
                        t.Month=sdf3.format(date);
                        SimpleDateFormat sdf4 = new SimpleDateFormat("dd");
                        t.day=sdf4.format(date);
			setMarker(t);
                        setMarkerRQ(t);
                        String msg ="Success";
                        OutputStream outstr = response.getOutputStream();
			ObjectOutputStream oos = new ObjectOutputStream(outstr);
			oos.writeObject(msg);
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
