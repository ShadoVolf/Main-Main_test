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
import java.util.Vector;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import marker.GetMskCode;
import servlets.marker.getTextOptions;
import servlets.service.DataConverter;

/**
 *
 * @author User
 */
public class GetMarkerNumbers extends HttpServlet {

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
            out.println("<title>Servlet GetMarkerNumbers</title>");  
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet GetMarkerNumbers at " + request.getContextPath () + "</h1>");
            out.println("</body>");
            out.println("</html>");
             */
        } finally {            
            out.close();
        }
    }
    
    private static String getSpcSerial(String spc, String msk,Connection base){
         String t =null;
         String MSK;
         if (msk.contains("-")){
                MSK=GetMskCode.getMskKod(msk); 
         }
         else {
            MSK=msk; 
         }
   
        try {

           
            Vector temp=getTextOptions.getSpcParameters(spc, MSK);

            String sql;
            if(temp.get(4).toString().equals("хср")){
            sql="Select * from `marker_letter` where garmonic='"+temp.get(0).toString() 
                    +"' and Vac='"+temp.get(2).toString()+"' and Otdel='"+temp.get(1).toString()+"' and TypeRK='хср'";    
            }
            else if (temp.get(5).toString().equals("26")){
                sql="Select * from `marker_letter` where garmonic='"+temp.get(0).toString() 
                    +"' and Vac='"+temp.get(2).toString()+"' and Otdel='"+temp.get(1).toString()+"' and TypeRK='Б'"; 
                
            }
            else {
            sql="Select * from `marker_letter` where garmonic='"+temp.get(0).toString() 
                    +"' and Vac='"+temp.get(2).toString()+"' and Otdel='"+temp.get(1).toString()+"' and TypeRK='0'";
            }
            PreparedStatement statement = base.prepareStatement(sql);
            
            ResultSet rs = statement.executeQuery();
            
           if(rs.first()){ 
            t=rs.getString("letter");
           }
            statement.close();
            
        
        
        }
        catch (SQLException ex) {
        System.err.print("Error  get spc serial");
        ex.printStackTrace();
        }
        
        
        return t;
    }
    public static String getLastNumber(String spc,String msk,Connection base){
         String n = null;

        try {
                 
            String sql="Select `N` ,`End` from `marker` where SerialF='"+getSpcSerial(spc,msk,base)+"' order by End";           
            PreparedStatement statement = base.prepareStatement(sql);
            ResultSet rs = statement.executeQuery();
            if(rs.first()){ 
            rs.last();
            n=rs.getString("End");
            }
            statement.close();
            
        }
        catch (SQLException ex) {
        System.err.print("Error  get last number");
        ex.printStackTrace();
        }
        
        
        return n;
    }   
    public static Vector getNumbers(String spc, String N, String msk){
         Vector pos = new Vector();
         String firstN = null,lastN = null;
  
        try {
            Connection base = Connect.getConnection("mySql");
            String Lnold=getLastNumber(spc,msk,base);
            int Fn,Ln;
            Fn=Integer.parseInt(Lnold.substring(2,6))+1;
            int count=Integer.parseInt(N);
            String ser;
            if(Fn+count<9999){
                ser=Lnold.substring(0,2);
                firstN=DataConverter.CreateSerNum(ser, Fn);
                Ln=Fn+count-1;
                lastN=DataConverter.CreateSerNum(ser, Ln);        
            }
            else {
                  String temp=Lnold.substring(1,2);
                  String temp2 = null;
                  PreparedStatement statement = base.prepareStatement("Select * from `english`");
                  ResultSet rs = statement.executeQuery(); 
                  rs.first(); 
                  if(rs.getString(2).equals(temp)){
                      rs.next();
                      temp2=rs.getString(2);
                  }
                  while(rs.next()){
                      if(rs.getString(2).equals(temp)){
                      rs.next();
                      temp2=rs.getString(2);
                      break;
                  }
                  }
                  ser=getSpcSerial(spc,msk,base)+temp2;
                  Fn=1;
                 firstN=DataConverter.CreateSerNum(ser, Fn);
                 Ln=Fn+count-1;
                 lastN=DataConverter.CreateSerNum(ser, Ln);
           
                  statement.close();
                  
            }
           
            
            base.close();
        
        
        }
        catch (SQLException ex) {
        System.err.print("Error  get numbers");
        }
        pos.addElement(firstN);
        pos.addElement(lastN);
        
        return pos;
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
                        String spc =echo.get(0).toString();
                        String N =(String) echo.get(1);
                        String msk =(String) echo.get(2);
                        Vector t=null;
			if (Integer.parseInt(N)>0){
                        t =getNumbers(spc,N,msk); 
                        }
                        OutputStream outstr = response.getOutputStream();
			ObjectOutputStream oos = new ObjectOutputStream(outstr);
			oos.writeObject(t);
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
