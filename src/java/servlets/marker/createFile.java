/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.marker;

import Admin.DB.Connect.Connect;
import Admin.DB.Write.SaveIntoBase;
import Admin.Servers.ServerDate;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import marker.FontString;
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
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import marker.Draw_Figure;
import marker.GetMskCode;
import marker.MarkerFile;
import servlets.Options.NPK2ServerConstants;

import servlets.service.GetElementByID;
import servlets.service.GetElementsArray;

/**
 *
 * @author User
 */
public class createFile extends HttpServlet {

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
            out.println("<title>Servlet createFile</title>");  
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet createFile at " + request.getContextPath () + "</h1>");
            out.println("</body>");
            out.println("</html>");
             */
        } finally {            
            out.close();
        }
    }
     private Vector createFile_1(Vector opt){
        Vector text = new Vector();
        
        Vector options=getOptions(opt.get(0).toString());
        String power="lamp "+options.get(17).toString();
        String freq="freq "+ options.get(19).toString();
        String speed="velocity "+ options.get(18).toString();
       text.addElement(power);
       text.addElement(freq);
       text.addElement(speed);
       String FontID=options.get(16).toString();
       Vector mskopt =getTextOptions.getSpcParameters(opt.get(0).toString(), GetMskCode.getMskKod(opt.get(3).toString()));
       if (mskopt.get(6).toString().equals("117")){
           FontID="18";
       }
        Vector GetFontString = FontString.GetFontString(2, FontID);
        for (Object GetFontString1 : GetFontString) {
            text.addElement(GetFontString1);
        }
        
       String mtext=null;
       String textN;
       String FontType=FontString.GetFontType(FontID);
       if (FontType.equals("TTF")){
           textN="ttstring";
       }
       else {
           textN="text";
       }
       String step = "rmove 0,"+options.get(7).toString();
       if(!opt.get(4).toString().equals("")){
           
        if (options.get(8).toString().equals("0")){
       String mtext1=textN+" \""+opt.get(4).toString()+"\"";
       text.addElement(mtext1); 
       text.addElement(step);
       }
       else{ 
       String mtext1="ringwrite \""+opt.get(4).toString()+"\""+","+options.get(8).toString()+","+options.get(9).toString()+",5";  
       text.addElement(mtext1);
       }
       
       }
       if (options.get(8).toString().equals("0")){
       mtext=textN+"\""+opt.get(1).toString()+"\"";
       text.addElement(mtext);
       String step2="rmove "+options.get(13).toString()+","+options.get(7).toString();
       text.addElement(step2);
       }
       else{
      mtext="ringwrite \""+opt.get(1).toString()+"\""+","+options.get(8).toString()+","+options.get(15).toString()+",5";  
      text.addElement(mtext);
       }
       
       
       String date=null;
       if (options.get(8).toString().equals("0")){
       date="date \""+getTextOptions.getDateFormat_1()+"\"";
       text.addElement(date);
       String step1="rmove "+options.get(12).toString()+","+options.get(11).toString();
       text.addElement(step1);
       }
       else{
        Locale ru = new Locale("ru");
       SimpleDateFormat dateFormat = new SimpleDateFormat("yyMM");
       
       Date datef = new Date();   
        date="ringwrite \""+datef+"\","+options.get(8).toString()+","+options.get(10).toString()+",5";   
        text.addElement(date);
       }
       
       
       String N=opt.get(2).toString();
       String counter = null;
       
      counter=FontString.GetCounterString(FontID, N,1);
      
  
       String textcounter = null;
       
       textcounter="counter \"Counter 1\" ";
      
       text.addElement(counter);
       text.addElement(textcounter);
      
       
       boolean t=testNom(opt.get(0).toString());
       String pr=getTextOptions.getPriemka(GetMskCode.getMskKod(opt.get(3).toString()));
       int pri;
        if (null!=pr){
       pri=Integer.parseInt(pr);
       }
       else {
           pri=0;
       }
       boolean smd = false;
       if (mskopt.get(3).toString().equals("2") & !mskopt.get(1).toString().equals("4")){
           smd=true;
       }
       if (mskopt.get(3).toString().equals("1") || t==true||smd==true){
       if (options.get(7).toString().equals("-1.5")){   
        text.addElement("rmove 3,1.5");
        if (pri>=3){
        text.addElement("rotate 45");
        text.addElement("box 0.8");
        text.addElement("rotate 0");
        }
        text.addElement("rmove -6,0");
        text.addElement("circle 0.6,0.6,64");
       }
       else if (options.get(7).toString().equals("-2.5")){
        text.addElement("rmove 1.5,2.5"); 
        text.addElement("rotate 45");
        text.addElement("box 1.2");
        text.addElement("rotate 0");
        text.addElement("rmove -7,0");
        text.addElement("circle 0.9,0.9,64");
       }
       else if (options.get(7).toString().equals("-1.4")){
        text.addElement("rmove 1.8,1.5"); 
        text.addElement("rotate 45");
        text.addElement("box 0.8");
        text.addElement("rotate 0");
        text.addElement("rmove -3.5,0");
        text.addElement("circle 0.7,0.7,64");
       }
       else if (options.get(7).toString().equals("-2.4")){
        text.addElement("rmove 4,2"); 
        text.addElement("rotate 45");
        text.addElement("box 1.2");
        text.addElement("rotate 0");
        text.addElement("rmove -8,0");
        text.addElement("circle 0.9,0.9,64");
       }
       else {
         text.addElement("rmove 2.5,1.5");  
         text.addElement("rotate 45");
        text.addElement("box 0.8");
        text.addElement("rotate 0");
        text.addElement("rmove -7,0");
        text.addElement("circle 0.9,0.9,64");
       }
        
       }
       else {
             boolean korp=false;
           if (mskopt.get(7).toString().equals("28")|| mskopt.get(7).toString().equals("39")){
               korp=true;
           }
        if (mskopt.get(5).toString().equals("25") || mskopt.get(6).toString().equals("18")|| mskopt.get(6).toString().equals("19")){
            if (!korp){
       if (options.get(7).toString().equals("-1.5")){   
        text.addElement("rmove 3,2.5");
        text.addElement("rmove -6,-1");
        text.addElement("circle 0.6,0.6,64");
       }
       else if (options.get(7).toString().equals("-2.5")){
        text.addElement("rmove 1.5,2.5"); 
        text.addElement("rmove -6,0");
        text.addElement("circle 1,1,64");
       }
       else if (options.get(7).toString().equals("-1.4")){
        text.addElement("rmove 1.8,2.5"); 
        text.addElement("rmove -3.5,0");
        text.addElement("circle 0.7,0.7,64");
       }
       else {
         text.addElement("rmove 2.5,2.5"); 
        text.addElement("rmove -6,0");
        text.addElement("circle 1,1,64");
       }
            }
       }
       }
        
        
        return text;
     }
     private Vector createFile_Filtr_Laser1(Vector opt, int LaserType){
       Vector text = new Vector();
         try {
             String power;
            String freq;
            String speed;
            String Nom_ID=GetNomByID.getIDByNom(opt.get(0).toString());
            Vector Numbers=(Vector)opt.get(1);
            GetElementsArray t= new GetElementsArray("mySql","marker_text_filtr");
            Vector Fields = new Vector();         
            Fields.addElement("X_Size");
            Fields.addElement("Y_Size");
            Fields.addElement("Font_ID_Laser1");
            Fields.addElement("Power_Text_Laser1");
            Fields.addElement("Power_Picture_Laser1");
            Fields.addElement("Freq_Text_Laser1");
            Fields.addElement("Freq_Picture_Laser1");
            Fields.addElement("Speed_Text_Laser1");
            Fields.addElement("Speed_Picture_Laser1");
            Fields.addElement("Logo_Positon");
            Fields.addElement("Num_Position");
            Fields.addElement("Date_Position");
            Fields.addElement("N_Position");
            Fields.addElement("Enter_Position");
            Fields.addElement("EX_Position");
            Fields.addElement("VP_Position");
            Fields.addElement("VP_Size");
            Fields.addElement("OTK_Position");
            Fields.addElement("OTK_Size");
            Fields.addElement("X_Scale");
            Fields.addElement("Y_Scale");
            Fields.addElement("Status_Position");
            Fields.addElement("TextPosition");
            Fields.addElement("Power_Picture_Laser1_2");
            Fields.addElement("Power_Text_Laser1_2");
            Vector Filtr_Text=t.GetElementsHashMap(Nom_ID,"Nom_ID",null,"0");
            HashMap Filtr_text_hash=(HashMap)Filtr_Text.get(0);
             
            GetElementsArray t1= new GetElementsArray("mySql","Marker_regime_Filtr");
            Vector Filtr_Regime=t1.GetElementsHashMap(GetNomByID.getKorpusByID(Nom_ID),"ID", Fields, "0");
            HashMap Filtr_Regime_hash=(HashMap)Filtr_Regime.get(0);
            if (LaserType==1 || LaserType==2){
                String scale="Scale "+Filtr_Regime_hash.get("X_Scale").toString()+","+Filtr_Regime_hash.get("Y_Scale").toString();
                text.addElement(scale);
            }
            text.addElement("Power 0");
            text.addElement("Speed 2000");
            text.addElement("BOX "+Filtr_Regime_hash.get("X_Size").toString()+","+Filtr_Regime_hash.get("Y_Size").toString());
            if (Filtr_text_hash.get("Logo").toString().equals("1")){
                if (LaserType==1){
                  power="Power "+Filtr_Regime_hash.get("Power_Picture_Laser1").toString();
                }
                else {
                  power="Power "+Filtr_Regime_hash.get("Power_Picture_Laser1_2").toString();  
                }
            freq="Freq "+ Filtr_Regime_hash.get("Freq_Picture_Laser1").toString();
            speed="Speed "+ Filtr_Regime_hash.get("Speed_Picture_Laser1").toString();
            text.addElement(power);
            text.addElement(freq);
            text.addElement(speed);
            text.addElement("vpa "+Filtr_Regime_hash.get("Logo_Positon").toString());
            text.addElement("include \""+NPK2ServerConstants.MarkerM10temp+opt.get(3).toString()+".vec\"");
            
            }
            
 
            Vector GetFontString = FontString.GetFontString(1, Filtr_Regime_hash.get("Font_ID_Laser1").toString());
            for (Object GetFontString1 : GetFontString) {
                text.addElement(GetFontString1);
            }
            if (LaserType==1){  
                power="Power "+Filtr_Regime_hash.get("Power_Text_Laser1").toString();
            }
            else {
               power="Power "+Filtr_Regime_hash.get("Power_Text_Laser1_2").toString(); 
            }
            freq="Freq "+ Filtr_Regime_hash.get("Freq_Text_Laser1").toString();
            speed="Speed "+ Filtr_Regime_hash.get("Speed_Text_Laser1").toString();
            text.addElement(power);
            text.addElement(freq);
            text.addElement(speed);
            
            text.addElement("vpa "+Filtr_Regime_hash.get("Num_Position").toString());
             if (Filtr_text_hash.get("Text").toString().equals("1") & Filtr_text_hash.get("Type").toString().equals("0")){
                    GetElementByID strt = new GetElementByID("mySql","Nomenklatura");
                    String TextStr=strt.get(Nom_ID,"TextSTR", "ID");
                    if (!opt.get(2).toString().equals("---")){
             //  if (Filtr_text_hash.get("Dop_New_Str").toString().equals("True")){
                   
               //}
               //else {
                    text.addElement("Text \""+TextStr+"-"+opt.get(2).toString()+"\"");
               //}
            }
            else {
              text.addElement("Text \""+TextStr+"\"");  
            } 
                }
             else if (Filtr_text_hash.get("Type").toString().equals("1") & Filtr_text_hash.get("Text").toString().equals("0") ){
            if (!opt.get(2).toString().equals("---")){
               
            text.addElement("Text \""+opt.get(0).toString()+"-"+opt.get(2).toString()+"\"");
            }
            else {
              text.addElement("Text \""+opt.get(0).toString()+"\"");  
            }
             }
            else if (Filtr_text_hash.get("Type").toString().equals("1") & Filtr_text_hash.get("Text").toString().equals("1") ){
                GetElementByID strt = new GetElementByID("mySql","Nomenklatura");
              String TextStr=strt.get(Nom_ID,"TextSTR", "ID");
              String TextStr2;
              if (!opt.get(2).toString().equals("---")){
            if (Filtr_text_hash.get("Dop_New_Str").toString().equals("1")){
                  TextStr2=opt.get(2).toString(); 
                   text.addElement("Text \""+TextStr+"\""); 
               }
            else{
               TextStr2=strt.get(Nom_ID,"TextSTR2", "ID");   
               text.addElement("Text \""+TextStr+"-"+opt.get(2).toString()+"\"");
            }
                  
            }
            else {
                  TextStr2=strt.get(Nom_ID,"TextSTR2", "ID"); 
                  text.addElement("Text \""+TextStr+"\""); 
            }   
              
            text.addElement("vpa "+Filtr_Regime_hash.get("TextPosition").toString());  
                   
             text.addElement("Text \""+TextStr2+"\"");        

            } 
            if (Filtr_text_hash.get("Date_B").toString().equals("1")){
                text.addElement("vpa "+Filtr_Regime_hash.get("Date_Position").toString());
                SimpleDateFormat dateFormat = new SimpleDateFormat(Filtr_text_hash.get("Date_Format").toString());
               text.addElement("Text \""+dateFormat.format(new Date())+"\"");  
            }
            /*
            if (Filtr_text_hash.get("N").toString().equals("1")){
                String counterPos="vpa "+Filtr_Regime_hash.get("N_Position").toString();
            
            String counter="counter 1,"+Numbers.get(0).toString() +",999,1";
            String counter1="textcounter 1,3,0,1";
            if (Filtr_text_hash.get("N_Second_Side").toString().equals("1")){
                counter="!"+counter;
                counter1="!"+counter1;
                counterPos="!"+counterPos;
            }
            text.addElement(counterPos);
            text.addElement(counter);
            text.addElement(counter1);
            }
            
           if (Filtr_text_hash.get("N").toString().equals("1")){

    // --- Number_Z: сколько изделий в серии ---
    int numberZ = 1;
    try {
        Object nzObj = Filtr_text_hash.get("Number_Z");
        if (nzObj != null) numberZ = Integer.parseInt(nzObj.toString());
    } catch (Exception e) { numberZ = 1; }
    if (numberZ < 1) numberZ = 1;

    // --- Начальное значение номера (из opt.get(1) — Numbers.get(0)) ---
    int start;
    try {
        start = Integer.parseInt(Numbers.get(0).toString());
    } catch (Exception e) { start = 1; }

    // Конечное значение для ведущего счётчика: ровно numberZ значений.
    // Начало и конец включительно, поэтому end = start + numberZ - 1.
    //int end = start + numberZ - 1;

    String nPos = Filtr_Regime_hash.get("N_Position").toString();
    boolean secondSide = "1".equals(Filtr_text_hash.get("N_Second_Side").toString());
    String b = secondSide ? "!" : "";

    // --- Определяем счётчики ---
    // counter 1 - ведущий: цикл start..end
    // counter 2 - ведомый: серия, шаг 1, ведущий = 1
    text.addElement("counter 1," + "1" + "," + numberZ + ",1,,");
    text.addElement("counter 2," + start + ",999,1,1");

    // --- Выводим ВЕДОМЫЙ (серия) на основной позиции ---
    text.addElement(b + "vpa " + nPos);
    text.addElement(b + "textcounter 2,3,0,1");

    // --- Продвигаем ВЕДУЩИЙ ---
    text.addElement(b + "stepcounter 1,1");

    // --- Выводим ВЕДУЩИЙ на «второй стороне» (его вывод тоже модифицирует) ---
    //     Если вторая сторона не нужна — пользователь уберёт эту пару строк позже,
    //     но она нужна для корректного инкремента.
    //text.addElement(b + "vpa " + nPos);
    //text.addElement(b + "textcounter 1,3,0,1");
}
 */          
if (Filtr_text_hash.get("N").toString().equals("1")){

    // --- Сколько изделий в серии (Number_Z) ---
    int numberZ = 1;
    try {
        Object nzObj = Filtr_text_hash.get("Number_Z");
        if (nzObj != null) numberZ = Integer.parseInt(nzObj.toString());
    } catch (Exception e) { numberZ = 1; }
    if (numberZ < 1) numberZ = 1;

    // --- Число знаков серийного номера (N_Digit_Count) ---
    int digitCount = 3;                      // поведение по умолчанию — как раньше
    try {
        Object dcObj = Filtr_text_hash.get("N_Digit_Count");
        if (dcObj != null) digitCount = Integer.parseInt(dcObj.toString());
    } catch (Exception e) { digitCount = 3; }
    if (digitCount < 1)  digitCount = 1;
    if (digitCount > 10) digitCount = 10;

    // Верхняя граница для счётчика 2 (10^digitCount - 1):
    // 2 знака -> 99, 3 -> 999, 4 -> 9999
    int counterMax = (int)Math.pow(10, digitCount) - 1;

    // --- Начальное значение номера (из opt.get(1) — Numbers.get(0)) ---
    int start;
    try {
        start = Integer.parseInt(Numbers.get(0).toString());
    } catch (Exception e) { start = 1; }

    String nPos = Filtr_Regime_hash.get("N_Position").toString();
    boolean secondSide = "1".equals(Filtr_text_hash.get("N_Second_Side").toString());
    String b = secondSide ? "!" : "";

    // --- Определяем счётчики ---
    // counter 1 — ведущий: цикл 1..numberZ (кол-во изделий в серии)
    // counter 2 — ведомый: начинается с start, шаг 1, мастер = 1
    text.addElement("counter 1," + "1" + "," + numberZ + ",1,,");
    text.addElement("counter 2," + start + "," + counterMax + ",1,1");

    // --- Выводим ВЕДОМЫЙ (серийный номер) ---
    // Второй параметр textcounter — ширина номера в знаках
    text.addElement(b + "vpa " + nPos);
    text.addElement(b + "textcounter 2," + digitCount + ",0,1");

    // --- Продвигаем ВЕДУЩИЙ ---
    text.addElement(b + "stepcounter 1,1");
}           
           
             if (Filtr_text_hash.get("Enter").toString().equals("1")){
                 if (Filtr_text_hash.get("Enter_Char").toString().contains("|")){
                     String FirstLatter=Filtr_text_hash.get("Enter_Char").toString().substring(0, 1);
                     String SecondLatter=Filtr_text_hash.get("Enter_Char").toString().substring(2, 3);
                     text.addElement("vpa "+Filtr_Regime_hash.get("Enter_Position").toString());
                     text.addElement("Text \""+FirstLatter+"\"");
                     text.addElement("vpa "+Filtr_Regime_hash.get("OTK_Position").toString());
                     text.addElement("Text \""+SecondLatter+"\"");
                 }
                 
                 else {
            text.addElement("vpa "+Filtr_Regime_hash.get("Enter_Position").toString());
             text.addElement("Text \""+Filtr_text_hash.get("Enter_Char").toString()+"\"");
                 }
            }
             
             
             
              if (Filtr_text_hash.get("Ex").toString().equals("1")){
                  if (Filtr_text_hash.get("Ex_Char").toString().contains("|")){
                     String FirstLatter=Filtr_text_hash.get("Ex_Char").toString().substring(0, 1);
                     String SecondLatter=Filtr_text_hash.get("Ex_Char").toString().substring(2, 3);
                     text.addElement("vpa "+Filtr_Regime_hash.get("EX_Position").toString());
                     text.addElement("Text \""+FirstLatter+"\"");
                     text.addElement("vpa "+Filtr_Regime_hash.get("VP_Position").toString());
                     text.addElement("Text \""+SecondLatter+"\"");
                 }

                  else {  
                       text.addElement("vpa "+Filtr_Regime_hash.get("EX_Position").toString());
                        text.addElement("Text \""+Filtr_text_hash.get("Ex_Char").toString()+"\"");
                  }
            }
              if (Filtr_text_hash.get("OTK").toString().equals("1")){
            text.addElement("vpa "+Filtr_Regime_hash.get("OTK_Position").toString());
            text.addElement("circle "+Filtr_Regime_hash.get("OTK_Size").toString()+","+Filtr_Regime_hash.get("OTK_Size").toString()+",64");
            if (Filtr_text_hash.get("OTK_Char").toString().equals("0")){
                
            }
            else{
             text.addElement("Text \""+Filtr_text_hash.get("OTK_Char").toString()+"\"");
            }
            }  
             if (opt.get(4).toString().equals("2")){
             text.addElement("vpa "+Filtr_Regime_hash.get("Status_Position").toString());
             text.addElement("Text \"O.\"");
            } 
            if (Filtr_text_hash.get("VP").toString().equals("1")){
            text.addElement("vpa "+Filtr_Regime_hash.get("VP_Position").toString());
            text.addElement("rotate 45");
            text.addElement("Scale 1,1.5");
            text.addElement("box "+Filtr_Regime_hash.get("VP_Size").toString()+","+Filtr_Regime_hash.get("VP_Size").toString());
            text.addElement("Scale 1,1");
            text.addElement("rotate 0");
            
             
            }   
            
        } catch (SQLException ex) {
            Logger.getLogger(createFile.class.getName()).log(Level.SEVERE, null, ex);
        }
        return text;
    }
     private Vector createFile_Filtr_Laser2(Vector opt){
       Vector text = new Vector();
         try {
             String power;
            String freq;
            String speed;
            String Nom_ID=GetNomByID.getIDByNom(opt.get(0).toString());
            Vector Numbers=(Vector)opt.get(1);
            GetElementsArray t= new GetElementsArray("mySql","marker_text_filtr");
            Vector Fields = new Vector();         
            Fields.addElement("X_Size");
            Fields.addElement("Y_Size");
            Fields.addElement("Font_ID_Laser2");
            Fields.addElement("Power_Text_Laser2");
            Fields.addElement("Power_Picture_Laser2");
            Fields.addElement("Freq_Text_Laser2");
            Fields.addElement("Freq_Picture_Laser2");
            Fields.addElement("Speed_Text_Laser2");
            Fields.addElement("Speed_Picture_Laser2");
            Fields.addElement("Logo_Positon");
            Fields.addElement("Num_Position");
            Fields.addElement("Date_Position");
            Fields.addElement("N_Position");
            Fields.addElement("Enter_Position");
            Fields.addElement("EX_Position");
            Fields.addElement("VP_Position");
            Fields.addElement("VP_Size");
            Fields.addElement("OTK_Position");
            Fields.addElement("OTK_Size");
            Fields.addElement("X_Scale");
            Fields.addElement("Y_Scale");
            Fields.addElement("Status_Position");
            Fields.addElement("TextPosition");
            Vector Filtr_Text=t.GetElementsHashMap(Nom_ID,"Nom_ID",null,"0");
            HashMap Filtr_text_hash=(HashMap)Filtr_Text.get(0);
             
            GetElementsArray t1= new GetElementsArray("mySql","Marker_regime_Filtr");
            Vector Filtr_Regime=t1.GetElementsHashMap(GetNomByID.getKorpusByID(Nom_ID),"ID", Fields, "0");
            HashMap Filtr_Regime_hash=(HashMap)Filtr_Regime.get(0);
          
            //String scale="Scale "+Filtr_Regime_hash.get("X_Scale").toString()+","+Filtr_Regime_hash.get("Y_Scale").toString();
            //text.addElement(scale);
            text.addElement("lamp 0");
            text.addElement("velocity 2000");
            text.addElement("box "+Filtr_Regime_hash.get("X_Size").toString()+","+Filtr_Regime_hash.get("Y_Size").toString());
            if (Filtr_text_hash.get("Logo").toString().equals("1")){
            power="lamp "+Filtr_Regime_hash.get("Power_Picture_Laser2").toString();
            freq="freq "+ Filtr_Regime_hash.get("Freq_Picture_Laser2").toString();
            speed="velocity "+ Filtr_Regime_hash.get("Speed_Picture_Laser2").toString();
            text.addElement(power);
            text.addElement(freq);
            text.addElement(speed);
            text.addElement("amove "+Filtr_Regime_hash.get("Logo_Positon").toString());
            text.addElement("loadpcxdotss "+NPK2ServerConstants.MarkerLNCStemp+opt.get(3).toString()+".pcx\",20, 0, 1, 1 # file name, lpm, positive/negative, laseron(us), laseroff(us)");
            }
            
 
            Vector GetFontString = FontString.GetFontString(2, Filtr_Regime_hash.get("Font_ID_Laser2").toString());
            for (Object GetFontString1 : GetFontString) {
                text.addElement(GetFontString1);
            }
            power="lamp "+Filtr_Regime_hash.get("Power_Text_Laser2").toString();
            freq="freq "+ Filtr_Regime_hash.get("Freq_Text_Laser2").toString();
            speed="velocity "+ Filtr_Regime_hash.get("Speed_Text_Laser2").toString();
            text.addElement(power);
            text.addElement(freq);
            text.addElement(speed);
            
            text.addElement("amove "+Filtr_Regime_hash.get("Num_Position").toString());
             if (Filtr_text_hash.get("Text").toString().equals("1") & Filtr_text_hash.get("Type").toString().equals("0")){
                    GetElementByID strt = new GetElementByID("mySql","Nomenklatura");
                    String TextStr=strt.get(Nom_ID,"TextSTR", "ID");
                    if (!opt.get(2).toString().equals("---")){
               
                    text.addElement("ttstring \""+TextStr+"-"+opt.get(2).toString()+"\"");
            }
            else {
              text.addElement("ttstring \""+TextStr+"\"");  
            } 
                }
             else if (Filtr_text_hash.get("Type").toString().equals("1") & Filtr_text_hash.get("Text").toString().equals("0") ){
            if (!opt.get(2).toString().equals("---")){
               
            text.addElement("ttstring \""+opt.get(0).toString()+"-"+opt.get(2).toString()+"\"");
            }
            else {
              text.addElement("ttstring \""+opt.get(0).toString()+"\"");  
            }
             }
            else if (Filtr_text_hash.get("Type").toString().equals("1") & Filtr_text_hash.get("Text").toString().equals("1") ){
                GetElementByID strt = new GetElementByID("mySql","Nomenklatura");
              String TextStr=strt.get(Nom_ID,"TextSTR", "ID");   
              if (!opt.get(2).toString().equals("---")){
           
                  text.addElement("ttstring \""+TextStr+"-"+opt.get(2).toString()+"\"");
            }
            else {
                  text.addElement("ttstring \""+TextStr+"\""); 
            }   
              
            text.addElement("amove "+Filtr_Regime_hash.get("TextPosition").toString());  
             String TextStr2=strt.get(Nom_ID,"TextSTR2", "ID");        
             text.addElement("ttstring \""+TextStr2+"\"");        

            } 
            if (Filtr_text_hash.get("Date_B").toString().equals("1")){
                text.addElement("amove "+Filtr_Regime_hash.get("Date_Position").toString());
                SimpleDateFormat dateFormat = new SimpleDateFormat(Filtr_text_hash.get("Date_Format").toString());
               text.addElement("ttstring \""+dateFormat.format(new Date())+"\"");  
            }
            if (Filtr_text_hash.get("N").toString().equals("1")){
            text.addElement("amove "+Filtr_Regime_hash.get("N_Position").toString());
            String counter = null;
             counter=FontString.GetCounterString(Filtr_Regime_hash.get("Font_ID_Laser2").toString(), Numbers.get(0).toString(),2);
             String textcounter = null;
             textcounter="counter \"Counter 1\" ";
            text.addElement(counter);
             text.addElement(textcounter);

            }
             if (Filtr_text_hash.get("Enter").toString().equals("1")){
                 if (Filtr_text_hash.get("Enter_Char").toString().contains("|")){
                     String FirstLatter=Filtr_text_hash.get("Enter_Char").toString().substring(0, 1);
                     String SecondLatter=Filtr_text_hash.get("Enter_Char").toString().substring(2, 3);
                     text.addElement("amove "+Filtr_Regime_hash.get("Enter_Position").toString());
                     text.addElement("ttstring \""+FirstLatter+"\"");
                     text.addElement("amove "+Filtr_Regime_hash.get("OTK_Position").toString());
                     text.addElement("ttstring \""+SecondLatter+"\"");
                 }
                 
                 else {
            text.addElement("amove "+Filtr_Regime_hash.get("Enter_Position").toString());
             text.addElement("ttstring \""+Filtr_text_hash.get("Enter_Char").toString()+"\"");
                 }
            }
             
             
             
              if (Filtr_text_hash.get("Ex").toString().equals("1")){
                  if (Filtr_text_hash.get("Ex_Char").toString().contains("|")){
                     String FirstLatter=Filtr_text_hash.get("Ex_Char").toString().substring(0, 1);
                     String SecondLatter=Filtr_text_hash.get("Ex_Char").toString().substring(2, 3);
                     text.addElement("amove "+Filtr_Regime_hash.get("EX_Position").toString());
                     text.addElement("ttstring \""+FirstLatter+"\"");
                     text.addElement("amove "+Filtr_Regime_hash.get("VP_Position").toString());
                     text.addElement("ttstring \""+SecondLatter+"\"");
                 }

                  else {  
                       text.addElement("amove "+Filtr_Regime_hash.get("EX_Position").toString());
                        text.addElement("ttstring \""+Filtr_text_hash.get("Ex_Char").toString()+"\"");
                  }
            }
              if (Filtr_text_hash.get("OTK").toString().equals("1")){
            text.addElement("amove "+Filtr_Regime_hash.get("OTK_Position").toString());
            text.addElement("circle "+Filtr_Regime_hash.get("OTK_Size").toString()+","+Filtr_Regime_hash.get("OTK_Size").toString()+",64");
            if (!Filtr_text_hash.get("OTK_Char").toString().equals("0")){
               text.addElement("ttstring \""+Filtr_text_hash.get("OTK_Char").toString()+"\""); 
            }
            }  
             if (opt.get(4).toString().equals("2")){
             text.addElement("amove "+Filtr_Regime_hash.get("Status_Position").toString());
             text.addElement("ttstring \"O.\"");
            } 
            if (Filtr_text_hash.get("VP").toString().equals("1")){
            text.addElement("amove "+Filtr_Regime_hash.get("VP_Position").toString());
            text.addElement("rotate 45");
            text.addElement("scale 1,1.5");
            text.addElement("box "+Filtr_Regime_hash.get("VP_Size").toString()+","+Filtr_Regime_hash.get("VP_Size").toString());
            text.addElement("scale 1,1");
            text.addElement("rotate 0");
            
             
            }   
            
        } catch (SQLException ex) {
            Logger.getLogger(createFile.class.getName()).log(Level.SEVERE, null, ex);
        }
        return text;
    }
    private Vector createFile(Vector opt,int LaserType){
        Vector text = new Vector();
        
        Vector options=getOptions(opt.get(0).toString());            
        String power;
        
        if (LaserType==1){
         String scale="Scale "+options.get(0).toString()+","+options.get(1).toString();
         text.addElement(scale);   
         power="Power "+options.get(2).toString();   
        }
        else {
         power="Power "+options.get(20).toString();    
        }
        String freq="Freq "+ options.get(3).toString();
        String speed="Speed "+ options.get(4).toString();
       text.addElement(power);
       text.addElement(freq);
       text.addElement(speed);
       String FontID=options.get(15).toString();
       Vector mskopt =getTextOptions.getSpcParameters(opt.get(0).toString(), GetMskCode.getMskKod(opt.get(3).toString()));
       if (mskopt.get(6).toString().equals("117")){
           FontID="19";
       }
        Vector GetFontString = FontString.GetFontString(1, FontID);
        for (Object GetFontString1 : GetFontString) {
            text.addElement(GetFontString1);
        }
       //text.addElement(options.get(5).toString());
       String mtext=null;
       String step = "vpr 0,"+options.get(7).toString();
       if(!opt.get(4).toString().equals("")){
           
        if (options.get(6).toString().equals("0")){
            //String tr=opt.get(4).toString().substring(2,opt.get(4).toString().length());
       String mtext1="Text "+opt.get(4).toString();
       text.addElement(mtext1); 
       text.addElement(step);
       }
       else{ 
       String mtext1="circletext "+options.get(6).toString()+","+options.get(8).toString()+","+opt.get(4).toString();  
       text.addElement(mtext1);
       }
       
       }
        if (options.get(6).toString().equals("0")){
       mtext="Text \""+opt.get(1).toString()+"\"";
       text.addElement(mtext);
       String step2;
       if (options.get(14).toString().equals("-1")){
       step2="vpr 0,"+options.get(13).toString();    
       }
       else {
       step2="vpr "+options.get(13).toString()+","+options.get(7).toString();
       }
       text.addElement(step2);
       }
       else{
      mtext="circletext "+options.get(6).toString()+","+options.get(14).toString()+","+opt.get(1).toString();  
      text.addElement(mtext);
       }
       
       
       String date=null;
       if (options.get(6).toString().equals("0")){
       date="Date "+getTextOptions.getDateFormat();
       text.addElement(date);
       String step1="vpr "+options.get(12).toString()+","+options.get(11).toString();
       text.addElement(step1);
       }
       else{
        Locale ru = new Locale("ru");
       SimpleDateFormat dateFormat = new SimpleDateFormat("yyMM");
       
       Date datef = new Date();   
        date="circletext "+options.get(6).toString()+","+options.get(9).toString()+","+dateFormat.format(datef);   
        text.addElement(date);
       }
       
       
       String N=opt.get(2).toString();
       String counter="counter 1,"+N.substring(2) +",99999,1";
       String textcounter = null;
       boolean t=testNom(opt.get(0).toString());
       String pr=getTextOptions.getPriemka(GetMskCode.getMskKod(opt.get(3).toString()));
       int pri;
       if (null!=pr){
       pri=Integer.parseInt(pr);
       }
       else {
           pri=0;
       }
       
       
       if (options.get(6).toString().equals("0")){
       textcounter="textcounter 1,4,0,1,,,"+N.substring(0,2);
       }
       else{
        textcounter="textcounter 1,4,0,1,"+options.get(6).toString()+","+options.get(10).toString()+","+N.substring(0,2);   
       }
       text.addElement(counter);
       text.addElement(textcounter);
       
       boolean smd = false;
       if (mskopt.get(3).toString().equals("2") & !mskopt.get(1).toString().equals("4")){
           smd=true;
       }
       if (mskopt.get(3).toString().equals("1") || t==true||smd==true){
       if (options.get(7).toString().equals("-1.5")){   
        text.addElement("vpr 2.4,1.5");
        if (pri>=3){
        text.addElement("rotate 45");
        text.addElement("box 0.8,0.8");
        text.addElement("rotate 0");
        text.addElement("scale 1,1");
       }
       }
       else if (options.get(7).toString().equals("-2.5")){
        text.addElement("vpr 3,3.5"); 
        if (pri>=3){
        text.addElement("rotate 45");
        text.addElement("scale 1,1.5");
        text.addElement("box 1,1");
        text.addElement("rotate 0");
        text.addElement("scale 1,1");
       }
       }
       else if (options.get(7).toString().equals("-2.4")){
        text.addElement("vpr 4,4.5"); 
        if (pri>=3){
        text.addElement("rotate 45");
        text.addElement("box 1,1");
        text.addElement("rotate 0");
        text.addElement("scale 1,1");
       }
       }
       else if (options.get(7).toString().equals("-1.4")){
        text.addElement("vpr 1.8,1.5");   
      if (pri>=3){
        text.addElement("rotate 45");
        text.addElement("box 0.8,0.8");
        text.addElement("rotate 0");
        text.addElement("scale 1,1");
       }
       }
        else if (options.get(7).toString().equals("-2.1")){
        text.addElement("vpr 4,2");   
      if (pri>=3){
        text.addElement("rotate 45");
        text.addElement("box 1.2,1.2");
        text.addElement("rotate 0");
        text.addElement("scale 1,1");
       }
       }
       else {
         text.addElement("vpr 2.5,1.5"); 
         if (pri>=3){
        text.addElement("rotate 45");
        text.addElement("box 0.8,0.8");
        text.addElement("rotate 0");
        text.addElement("scale 1,1");
       }
       }
       
        if (options.get(7).toString().equals("-1.5")){   
        text.addElement("vpr -5,0");
        text.addElement("circle 0.6,0.6,64");
       }
       else if (options.get(7).toString().equals("-2.5")){
        text.addElement("vpr -7,-0.7");  
        text.addElement("circle 1,1,64");
       }
       else if (options.get(7).toString().equals("-2.4")){
        text.addElement("vpr -9,-1.5");  
        text.addElement("circle 1,1,64");
       }
       else if (options.get(7).toString().equals("-1.4")){
        text.addElement("vpr -3.8,0");  
         text.addElement("circle 0.4,0.4,64");
       }
        else if (options.get(7).toString().equals("-2.1")){
        text.addElement("vpr -8,0");  
         text.addElement("circle 0.8,0.8,64");
       }
       else {
         text.addElement("vpr -5,0");   
         text.addElement("circle 0.6,0.6,64");
       }
        
        
       }
       
       else {
           boolean korp=false;
           if (mskopt.get(7).toString().equals("28")|| mskopt.get(7).toString().equals("39")){
               korp=true;
           }
       if (mskopt.get(5).toString().equals("25") || mskopt.get(6).toString().equals("18")|| mskopt.get(6).toString().equals("19")){
           if (!korp){
       if (options.get(7).toString().equals("-1.5")){   
        text.addElement("vpr 2.5,1.5");
        text.addElement("vpr -5,0");
        text.addElement("circle 0.4,0.4,16");
       }
       else if (options.get(7).toString().equals("-2.5")){
        text.addElement("vpr 2.5,2.5");   
        text.addElement("vpr -7,0");
        text.addElement("circle 0.9,0.9,16");
       }
       else if (options.get(7).toString().equals("-2.4")){
        text.addElement("vpr 2.5,2.5");   
        text.addElement("vpr -9,-1.5");
        text.addElement("circle 0.9,0.9,16");
       }
       else if (options.get(7).toString().equals("-1.4")){
        text.addElement("vpr 2,1.5");     
         text.addElement("vpr -4,0");
        text.addElement("circle 0.6,0.6,16");
       }
       else if (options.get(7).toString().equals("-4")){
        text.addElement("vpr 2,1.5");     
         text.addElement("vpr -7,2.5");
        text.addElement("circle 1,1,16");
       }
       else {
         text.addElement("vpr 2.5,1.5");     
         text.addElement("vpr -5,0");
        text.addElement("circle 0.4,0.4,16");
       }
           } 
       }
       }
        
        return text;
    }
    private boolean testNom (String spc){
        boolean result;
                GetElementByID k = new GetElementByID("mySql","marker_znak_VP");
                result=k.isNew(spc, "Name");
                return result;
                
    } 
   private Vector getOptions(String spc){
       Vector temp = new Vector();
        try {
            Connection base = Connect.getConnection("mySql");
            
            PreparedStatement statement = base.prepareStatement("Select * from `marker_regime` where KorpusID='"+getTextOptions.getKorpus(spc)+"'");         
            ResultSet rs = statement.executeQuery();           
            if (rs.first()){ 
            temp.addElement(rs.getString("scaleX"));//0
            temp.addElement(rs.getString("scaleY"));//1
            temp.addElement(rs.getString("T_power"));//2
            temp.addElement(rs.getString("T_freq"));//3
            temp.addElement(rs.getString("T_speed"));//4
            temp.addElement(rs.getString("font"));//5
            temp.addElement(rs.getString("radius"));//6
            temp.addElement(rs.getString("step"));//7
            temp.addElement(rs.getString("circleType"));//8
            temp.addElement(rs.getString("circleDate"));//9
            temp.addElement(rs.getString("circleN"));//10
            temp.addElement(rs.getString("stepDateY"));//11
            temp.addElement(rs.getString("stepDateX"));//12
            temp.addElement(rs.getString("stepX"));//13
            temp.addElement(rs.getString("circleF"));//14
            temp.addElement(rs.getString("Laser1_Font"));//15
            temp.addElement(rs.getString("Laser2_Font"));//16
            temp.addElement(rs.getString("T_Power_1"));//17
            temp.addElement(rs.getString("T_Speed_1"));//18
            temp.addElement(rs.getString("T_Freq_1"));//19
            temp.addElement(rs.getString("T_Power_2"));//20
            temp.addElement(rs.getString("P_Power_2"));//21
            }     
            statement.close();
            base.close();
        
        
        }
        catch (SQLException ex) {
        System.err.print("Error  get spc text");
        }
        
       
       return temp;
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
                        HashMap echo=(HashMap)inputFromApplet.readObject();
                        //Создаем выходной обьект LIST
                        ArrayList OUT = new ArrayList();
                          //Проверяем наличие номенклатуры в списке проверенных
                        if (RQ.Nomenklatura.RK.Data.isMarkerPass(echo.get("Nomenklatura").toString())){
                            //Проверяем тип изделия Резонатор (1) / Фильтр (2)
                            if (echo.get("ProductID").toString().equals("1")){
                                MarkerFile mr = new MarkerFile();
                                OUT=(ArrayList) mr.getResonator(echo);
                            }
                            else {
                           //****************Устаревший код***********************************************************     
                               Vector DataFiltr = (Vector)echo.get("FiltrData");
                               Vector temp=(Vector)DataFiltr.get(2);
                               Integer MType=Integer.valueOf(DataFiltr.get(0).toString());
                           //********************************************************************************************    
                               OUT=new ArrayList(createFile_Filtr_Laser1(temp,MType));
                            }   
                        }
                         else {
                             if (echo.get("ProductID").toString().equals("1")){
                                GetElementByID t = new GetElementByID("mySql","marker_control"); 
                                HashMap usl = new HashMap();
                                usl.put("MSK", echo.get("MSK").toString());
                                String Nom =t.get(usl, "Nomenklatura");
                                if (Nom==null){
                                    MarkerFile mr = new MarkerFile();
                                     mr.getResonator(echo);
                                     SaveIntoBase st = new SaveIntoBase("mySql","marker_control");
                                
                                      HashMap data = new HashMap();
                                      data.put("Nomenklatura", echo.get("Nomenklatura").toString());
                                      data.put("MSK", echo.get("MSK").toString());
                                      data.put("Status", 0);
                                      data.put("AddDate", ServerDate.getDB_STR());
                                
                                      // Преобразуем BufferedImage в массив байтов
                                      ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                      ImageIO.write(Draw_Figure.Create(mr.getDrawMap()), "jpg", baos);
                                      baos.flush();
                                      byte[] imageInByte = baos.toByteArray();
                                      baos.close();

                                       // Создаем поток ввода для массива байтов
                                      InputStream inputStream = new ByteArrayInputStream(imageInByte);
                                      boolean f=st.insert(data, inputStream, "View");
                                }   

                            }

                                OUT=new ArrayList();
                                OUT.add("TTFONT \"Arial\",2,1,20,0,0");
                                OUT.add("text \"Новая номенклатура обратитесь к технологу\"");
                        }  
		
                        OutputStream outstr = response.getOutputStream();
			ObjectOutputStream oos = new ObjectOutputStream(outstr);
			oos.writeObject(OUT);
			oos.flush();
			oos.close();
                       
		} catch (Exception e) {
			Logger.getLogger(FontString.class.getName()).log(Level.SEVERE, null, e);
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
