/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.measure;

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
import java.util.Date;
import java.util.Locale;
import java.util.Vector;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;


/**
 *
 * @author User
 */
public class AddSetup extends HttpServlet {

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
            out.println("<title>Servlet AddSetup</title>");  
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet AddSetup at " + request.getContextPath () + "</h1>");
            out.println("</body>");
            out.println("</html>");
             */
        } finally {            
            out.close();
        }
    }
    private void setSetup(String operator, String spc, String machine, String msk, String chamber, String firstPos, String endPos, int number, String file, String firstWheel, String lastWheel, String mType){
        
       
   
        try {
            
            Connection base = Connect.getConnection("mySql");
            Statement st = base.createStatement();
            String sql;
            Locale en = new Locale("en");
            DateFormat sdf = DateFormat.getDateTimeInstance(DateFormat.LONG, DateFormat.LONG, en);
            Date date = new Date();
            int ch = 0;
            if (chamber.equals("Камера 1")){
                ch=1;
            }
             if (chamber.equals("Камера 2")){
                ch=2;
            }
                    
            
            sql= "INSERT INTO `new_Setup` (SpcID,Machine,FileName,Operator,DateAdd,`All`,`Status`,`MSK`,BeginPos,EndPos,Chamber,firstWheel,lastWheel,StatusVisible,MeasureType) VALUES ('"+getSpcID(spc)+"','"+machine+"','"+file+"','"+operator+"','"+
                    sdf.format(date)+"','"+number+"','"+"Ожидание"+"','"+msk+"','"+firstPos+"','"+endPos+"','"+ch+"','"+firstWheel+"','"+lastWheel+"','1','"+mType+"')";
            st.executeUpdate(sql);
            st.close();
            base.close();
        
        
        }
        catch (SQLException ex) {
            
        System.err.print("Error  set setup");
        }

    }
    private  int getSpcID(String spc){
        int spcID =0;
             
   
        try {
           
           Connection base = Connect.getConnection("mySql");
            PreparedStatement statement = base.prepareStatement("Select * from `spc_main` where Name='"+spc+"'");
          
          
            ResultSet rs = statement.executeQuery();
            
            rs.first(); 
            spcID=rs.getInt(1);
          
          
            statement.close();
            base.close();
        
        
        }
        catch (SQLException ex) {
        System.err.print("Error  get logins");
        }
        
        
        return spcID;
     
     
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
                        String t0=(String)echo.get(0);
                        String t1=(String)echo.get(1);
                        String t2=(String)echo.get(2);
                        String t3=(String)echo.get(3);
                        String t4=(String)echo.get(4);
                        String t5=(String)echo.get(5);
                        String t6=(String)echo.get(6);
                        String t8=(String)echo.get(8);
                        String t9=(String)echo.get(9);
                        String t10=(String)echo.get(10);
                        String t11=(String)echo.get(11);
                        
                        int t7=(Integer)echo.get(7);
                        setSetup(t0,t1,t2,t3,t4,t5,t6,t7,t8,t9,t10,t11);
                        String t="Success";  
                        OutputStream outstr = response.getOutputStream();
			ObjectOutputStream oos = new ObjectOutputStream(outstr);
			oos.writeObject(t);
			oos.flush();
			oos.close();
                       
		} catch (Exception e) {
		e.printStackTrace();	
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
