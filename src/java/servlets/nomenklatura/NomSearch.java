/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.nomenklatura;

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
import java.util.Vector;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;


/**
 *
 * @author User
 */
public class NomSearch extends HttpServlet {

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
            out.println("<title>Servlet NomSearch</title>");  
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet NomSearch at " + request.getContextPath () + "</h1>");
            out.println("</body>");
            out.println("</html>");
             */
        } finally {            
            out.close();
        }
    }
private  Vector getNM(Vector temp){
        Vector types =new Vector();
        Vector names = new Vector();
        Vector data = new Vector();
        names.addElement("РКНомер");
        names.addElement("Корпус");
        names.addElement("Участок");
        names.addElement("Гармоника");
        names.addElement("ТУ");
     
   
        try {

            Connection base = Connect.getConnection("MSSql");
            Statement  st = base.createStatement();
            if (!temp.get(0).toString().equals("All")){
            data.addElement(GetTypeID.getTypeID(temp.get(0).toString()));
            }
            else {
            data.addElement("All");
            }
             if (!temp.get(1).toString().equals("All")){
            data.addElement(getKorpusID(temp.get(1).toString()));
            }
            else {
            data.addElement("All");
            }
             if (!temp.get(2).toString().equals("All")){
            data.addElement(getOtdelID(temp.get(2).toString()));
            }
            else {
            data.addElement("All");
            }
                if (!temp.get(3).toString().equals("All")){
            data.addElement(getGarmonicaID(temp.get(3).toString()));
            }
            else {
            data.addElement("All");
            }
                  if (!temp.get(4).toString().equals("All")){
            data.addElement(GetTUbyID.getTUID(temp.get(4).toString()));
            }
            else {
            data.addElement("All");
            }    
            
            String sql="Select * from Номенклатура where ";
            String sqlend=" Order by наименование";
            String tt=sql;
            int k=0;
            for (int i=0;i<data.size();i++){
                if (!data.get(i).toString().equals("All") & k==0){
                   tt=tt+names.get(i).toString()+"='"+data.get(i).toString()+"'";
                   k++;
                  }
                else if (!data.get(i).toString().equals("All") & k!=0){
                   tt=tt+"and "+names.get(i).toString()+"='"+data.get(i).toString()+"'"; 
                }
                
            }
            tt=tt+sqlend;
            ResultSet rs = st.executeQuery(tt);
                while(rs.next()){
                    types.addElement(rs.getString("наименование"));
                      
                     }
            
            st.close();
            base.close();
        
        
        }
        catch (SQLException ex) {
            
        System.err.print("Error  get nomenklatura");
        }
        
        
        return types;
    }

private  int getKorpusID(String temp){
        int id=0;
   
   
        try {

            Connection base = Connect.getConnection("MSSql");
            Statement  st = base.createStatement();
                    
            String sql="Select * from НомКорпусы where Корпус='"+temp+"'";

            ResultSet rs = st.executeQuery(sql);
            if (rs.next()){ 
            id=rs.getInt("код");
            }         
                   
            
            st.close();
            base.close();
        
        
        }
        catch (SQLException ex) {
           
        System.err.print("Error  get korpus id");
        }
        
        
        return id;
    }
 private  int getOtdelID(String temp){
        int id=0;;
     
   
        try {

            Connection base = Connect.getConnection("MSSql");
            Statement  st = base.createStatement();
                    
            String sql="Select * from Участки where Участок='"+temp+"'";

            ResultSet rs = st.executeQuery(sql);
            if (rs.next()){ 
            id=rs.getInt("код");
            }         
                   
            
            st.close();
            base.close();
        
        
        }
        catch (SQLException ex) {
            ex.printStackTrace();
        System.err.print("Error  get otdel id");
        }
        
        
        return id;
    }
 
 private  int getGarmonicaID(String temp){
        int id=0;
    
   
        try {

            Connection base = Connect.getConnection("mySql");
            PreparedStatement statement = base.prepareStatement("Select * from `tu_garmonica` where N='"+temp+"'");
            ResultSet rs = statement.executeQuery();
            if(rs.first()){ 
            id=rs.getInt("ID");
            }
            statement.close();
            base.close();
        
        
        }
        catch (SQLException ex) {
        System.err.print("Error  get garmonica ID");
        }
        
        
        return id;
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

			 Vector t =getNM(echo);    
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
