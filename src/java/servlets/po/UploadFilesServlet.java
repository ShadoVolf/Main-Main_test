/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.po;

import Admin.DB.Connect.Connect;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.sql.Connection;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;
import servlets.Dispatcher;
import servlets.GetPoNames;
import servlets.ProgramFile;
import Login.User;


/**
 *
 * @author User
 */
public class UploadFilesServlet extends Dispatcher  {
     ProgramFile pp = new ProgramFile(); 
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
            out.println("<title>Servlet UploadFilesServlet</title>");  
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet UploadFilesServlet at " + request.getContextPath () + "</h1>");
            out.println("</body>");
            out.println("</html>");
             */
        } finally {            
            out.close();
        }
    }
    private void processUploadedFile(FileItem item) throws Exception {
        File uploadetFile = null;
        File dirs=null;
        //выбираем файлу имя пока не найдём свободное
        GetPoNames ponames = new GetPoNames();
            Vector temp = ponames.getNames(null,pp.getSubRazdel());
            
            //String path = getServletContext().getRealPath("/Software/"+temp.get(3).toString()+"/"+temp.get(2).toString()+"/"+pp.getVersion()+"/"+item.getName());                   
            //String path1=getServletContext().getRealPath("/Software/"+temp.get(3).toString()+"/"+temp.get(2).toString()+"/"+pp.getVersion());
            String path = "C:/BitNamiJBossStack/jboss/welcome-content/Software/"+temp.get(3).toString()+"/"+temp.get(2).toString()+"/"+pp.getName()+"/"+pp.getVersion()+"/"+item.getName();                   
            String path1="C:/BitNamiJBossStack/jboss/welcome-content/Software/"+temp.get(3).toString()+"/"+temp.get(2).toString()+"/"+pp.getName()+"/"+pp.getVersion();
            dirs = new File(path1);
            uploadetFile = new File(path);  
            dirs.mkdirs();
            
        //создаём файл
        uploadetFile.createNewFile();
        //записываем в него данные
        item.write(uploadetFile);
        pp.setFileName(item.getName());
        pp.setSize(item.getSize());
    }
private void processFormField(FileItem item) {
        if(item.getFieldName().toString().equals("Name")){
            try {
                String caption = new String(item.getString().getBytes("ISO-8859-1"),"Cp1251");  
                String nam = URLDecoder.decode(caption,"Cp1251");  
                pp.setName(nam);
            } catch (UnsupportedEncodingException ex) {
                Logger.getLogger(UploadFilesServlet.class.getName()).log(Level.SEVERE, null, ex);
            }
        }  
        if(item.getFieldName().toString().equals("Note")){
             try {
                String caption = new String(item.getString().getBytes("ISO-8859-1"),"Cp1251");  
                String nam = URLDecoder.decode(caption,"Cp1251");  
                pp.setNote(nam); 
            } catch (UnsupportedEncodingException ex) {
                Logger.getLogger(UploadFilesServlet.class.getName()).log(Level.SEVERE, null, ex);
            }

        } 
       if(item.getFieldName().toString().equals("Version")){
          pp.setVersion(item.getString());  
        } 
       if(item.getFieldName().toString().equals("Razdel")){
          pp.setRazdel(item.getString());  
        } 
       if(item.getFieldName().toString().equals("SubRazdel")){
          pp.setSubRazdel(item.getString());  
        } 
    }
 private boolean savePoNote(ProgramFile ff){
    boolean t=true;
 
         try
           {

                Connection base = Connect.getConnection("mySql");
                System.out.println ("Database connection established");
                Statement st=base.createStatement();
                String sql="Insert into `po_main` (`Razdel`,`SubRazdel`,`Name`,`FileName`,`Note`,`AuthorID`,`Version`,`Date`,`FileSize`) values"+
                        "('"+ff.getRazdel()+"','"+ff.getSubRazdel()+"','"+ff.getName()+
                        "','"+ff.getFileName()+"','"+ff.getNote()+"','"+ff.getAuthorID()+"','"+ff.getVersion()+"','"+ff.getDate()+"','"+ff.getSize()+"')";
                st.executeUpdate(sql);
                st.close();
                base.close();
                t=true;
           }
           catch (Exception e)
           {   
               t=false;
               
               System.err.println ("Cannot connect to database server");
           }
         return t;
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
        request.setCharacterEncoding("Cp1251");
        
        boolean isMultipart = ServletFileUpload.isMultipartContent(request);
        if (!isMultipart) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        //request.setCharacterEncoding("Cp1251");  
        // Создаём класс фабрику
        DiskFileItemFactory factory = new DiskFileItemFactory();
 
        // Максимальный буфера данных в байтах,
        // при его привышении данные начнут записываться на диск во временную директорию
        // устанавливаем один мегабайт
        factory.setSizeThreshold(1024*1024);
         
        // устанавливаем временную директорию
        File tempDir = (File)getServletContext().getAttribute("javax.servlet.context.tempdir");
        factory.setRepository(tempDir);
         
        //Создаём сам загрузчик
        ServletFileUpload upload = new ServletFileUpload(factory);
        try {
            
            List items = upload.parseRequest(request);
            Iterator iter = items.iterator();
             
            while (iter.hasNext()) {
                FileItem item = (FileItem) iter.next();
 
                if (item.isFormField()) {
                    //если принимаемая часть данных является полем формы                   
                    processFormField(item);
                } else {
                    //в противном случае рассматриваем как файл
                    processUploadedFile(item);
                }
            }
            HttpSession session = request.getSession();
            ServletContext ctx = getServletContext();
            User user = (User) session.getAttribute("loginuser");
            pp.setAuthorID(Integer.toString(user.getUserID()));
            SimpleDateFormat sdf = new SimpleDateFormat ("dd.MM.yyyy hh:mm:ss");
 	    pp.setDate(sdf.format (new Date ()));
            
            
            if(savePoNote(pp)){
             ctx.setAttribute("File", pp); 
             this.forward("/WEB-INF/src/SuccessUpload.jsp", request, response);
            }
            else {
              this.forward("/WEB-INF/src/ErrorUpload.jsp", request, response);  
            }
                      
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        }      

    }

    /** 
     * Returns a short description of the servlet.
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Upload file to server";
    }// </editor-fold>
}
