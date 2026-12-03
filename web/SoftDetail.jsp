<%@page import="servlets.GetPo"%>
<%@page import="servlets.GetPoNames"%>
<%@page import="servlets.GetPoSubRazdel"%>
<%@page import="java.util.Vector"%>
<%@page import="servlets.GetPoRazdel"%>
<%@page import="java.util.Date"%>
<%@page import="java.text.SimpleDateFormat"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<head>
<meta http-equiv="content-type" content="text/html; charset=utf-8" />
 <jsp:useBean id="PoRazdel" class="servlets.SelectBean" scope="application"/>
<%
String Razdel=null;
String SubRazdel="";
String RazdelPath=null;
String SubRazdelPath=null;
String RazdelID;

GetPoNames tt = new GetPoNames();
Vector tt1= new Vector();
tt1=tt.getNames(PoRazdel.getID0(),PoRazdel.getID());
Razdel=tt1.get(1).toString();
SubRazdel=tt1.get(0).toString();
RazdelPath=tt1.get(3).toString();
SubRazdelPath=tt1.get(2).toString();
RazdelID=tt1.get(4).toString();

%>
<title>
    <%
    out.println(Razdel+"/"+SubRazdel);  
    
    %>
</title>
<meta name="keywords" content="" />
<jsp:useBean id="loginuser" class="Login.User" scope="application"/>

    
<meta name="description" content="" />
<link href="default.css" rel="stylesheet" type="text/css" />
<link href="style.css" rel="stylesheet" type="text/css" />
</head>

<body>
<div id="wrapper">
	<div id="header">
		<h1>П.О. </h1>
                <%!
        	String getFormattedDate ()
 	{
 	 	SimpleDateFormat sdf = new SimpleDateFormat ("dd.MM.yyyy hh:mm:ss");
 	 	return sdf.format (new Date ());
 	}
              %>
              
   <div  align="center">
                <h2> Добро пожаловать: <%=loginuser.getFName()%>   <%=loginuser.getName()%>  <%=loginuser.getPName()%></h2><br>
                <h3>   
                <div id="time"></div>
<script language="JavaScript">
   <!--
   var pos = document.getElementById("time");
   function time() {
      var today = new Date();
      var day_of_week = ["Воскресенье", "Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота"];
      var month_of_year = ["Января", "Февраля", "Марта", "Апреля","Май","Июня", "Июля", "Августа", "Сентября", "Октября", "Ноября", "Декабря"];
      var day_ = day_of_week[today.getDay()];
      var date_ = today.getDate();
      var month_ = month_of_year[today.getMonth()];
      var year_ = today.getFullYear();
      var hours_ = today.getHours();
      var min_ = today.getMinutes();
      var sec_ = today.getSeconds();
      var zerom = zeros = '';
      if(min_ < 10) zerom = '0';
      if(sec_ < 10) zeros = '0';
      pos.innerHTML = day_+' '+date_+' '+month_+' '+year_+' г. '+hours_+':'+zerom+min_+':'+zeros+sec_;
   }
   setInterval(time, 1);
   -->
</script>
   </div>             
	</div>
		
	<div id="newmenu" >
    <ul class="nav">
    
    <li><a  href="index.jsp">Главная</a> </li>
    <%
        String ref2="SoftSelect?Razdel0="+RazdelID;
      out.println("<li> <a href="+ref2+">"+Razdel+"</a>"); 
      out.println("<ul class=subs>"); 
      GetPoSubRazdel hg = new GetPoSubRazdel();
      Vector sub = hg.getRazdel(RazdelID);
      for (int i=0; i<sub.size(); i++){
           Vector progstemp1 =(Vector) sub.get(i);
           String ref1="SoftSelect?Razdel="+progstemp1.get(0).toString(); 
        
           out.println("<li> <a href="+ref1+">"+progstemp1.get(2).toString()+"</a> </li>");   
              }                 
      out.println("</ul>"); 
      out.println("</li>"); 
   %>
    <li><a  href="index.html">Назад</a>         
    </li>
    <%if (loginuser.getAccessLevel()<=1){
      out.println("<li> <a href=SelectUpload?Upload=1"+">Добавить </a> </li>"); 
      out.println("<li> <a href=SelectUpload?Refresh=1"+">Обновить </a> </li>"); 
    }%>
 
    </ul>
 </div>	   
  
  <div id="content1">
	
  <h4>
   

     <%
     int k=1;
     Vector porvec = new Vector();
     String SS=PoRazdel.getID();
     if (PoRazdel.getID0()!=null){
     GetPoSubRazdel por = new GetPoSubRazdel();
     porvec = por.getRazdel(PoRazdel.getID0());
     k=porvec.size();
     
     }
    for (int m=0;m<k;m++){  
    GetPo po = new GetPo();
    if (PoRazdel.getID0()!=null){
        Vector porvec1 =(Vector) porvec.get(m);
        SS=porvec1.get(0).toString();
       GetPoNames ttр = new GetPoNames();
       Vector ttр1= new Vector();
       ttр1=ttр.getNames(null,SS);
       Razdel=ttр1.get(1).toString();
       SubRazdel=ttр1.get(0).toString();
       RazdelPath=ttр1.get(3).toString();
       SubRazdelPath=ttр1.get(2).toString(); 
    }
    Vector temp=po.get(SS);
    out.println("<table border=2 align=left>");
    out.println("<caption>");
    out.println("<h2> <strong>");
    out.println(Razdel+"/"+SubRazdel);
     out.println("</h2> </strong>");
    out.println("</caption>");
    out.println("<tbody>");
    for (int j=0; j<temp.size();j++){
    Vector pr=(Vector) temp.get(j);
     out.println("<table border=2 align=left>");
    out.println("<tbody>");
    out.println("<tr>");
    out.println("<td><strong>Название: </strong></td>");
    out.println("<td>"+pr.get(3).toString() +"          Size:"+pr.get(9).toString()+"</td>");
    out.println("<td><strong>Версия: </strong></td>");
    out.println("<td>"+pr.get(7).toString() +"</td>");
    out.println("</tr>");
    out.println("<tr>");
    out.println("<td><strong>Скачать: </strong></td>");
    String ref="/Software/"+RazdelPath+"/"+SubRazdelPath+"/"+pr.get(3).toString()+"/"+pr.get(7).toString()+"/"+pr.get(4).toString();
    out.println("<td> <a href="+ref +">"+ pr.get(4).toString() +"</a></td>");
    out.println("<td><strong>Добавил: </strong></td>");
    out.println("</tr>");
    out.println("<tr>");
    out.println("<td><strong>Описание: </strong></td>");
    out.println("<td>"+pr.get(5).toString() +"</td>");
    out.println("<td>"+pr.get(6).toString() +"</td>");
    out.println("</tr>");
    out.println("</tbody>");
    out.println("</table>");
     }
       }
    %>

  
 </h4>   
 
</div>	  
</div>		
	
</body>
</html>
