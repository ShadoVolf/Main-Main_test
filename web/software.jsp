<%@page import="servlets.User"%>
<%@page import="servlets.GetLastPo"%>
<%@page import="servlets.GetPoSubRazdel"%>
<%@page import="java.util.Vector"%>
<%@page import="servlets.GetPoRazdel"%>
<%@page import="java.util.Date"%>
<%@page import="java.text.SimpleDateFormat"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<head>
<meta http-equiv="content-type" content="text/html; charset=utf-8" />
<title>Программное обеспечение</title>
<meta name="keywords" content="" />
 <%
              User loginuser = (User)session.getAttribute("loginuser");
              %>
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
    
    <li><a  href="index.jsp">Главная</a>
             
    </li>
     <%   
            GetPoRazdel h = new GetPoRazdel();                                    
            Vector progs = h.getRazdel();
          for (int j=0; j<progs.size(); j++){
          Vector progstemp =(Vector) progs.get(j);
          String ref="SoftSelect?Razdel0="+progstemp.get(0).toString();
           out.println("<li> <a href="+ref+">"+progstemp.get(1).toString()+"</a>");
            GetPoSubRazdel hg = new GetPoSubRazdel();
            Vector sub = hg.getRazdel(progstemp.get(0).toString());
            out.println("<ul class=subs>");
              for (int i=0; i<sub.size(); i++){
           Vector progstemp1 =(Vector) sub.get(i);
           String ref1="SoftSelect?Razdel="+progstemp1.get(0).toString(); 
           
           out.println("<li> <a href="+ref1+">"+progstemp1.get(2).toString()+"</a> </li>");   
              }
             out.println("  </ul> </li>");       
            }
        %>
 
    </ul>
 </div>	 
  <div id="content"> 
      <div id="allcol" align="left">
   <h2>
    Последние добавления   
   
    </h2> 
          <h4>
    <%   
             GetLastPo ls = new GetLastPo();                                    
            Vector lsv = ls.get();
          for (int j=0; j<lsv.size(); j++){
          Vector temp =(Vector) lsv.get(j);
          out.println("<ul>");
          out.println("<li> <h3>"+temp.get(3).toString()+"</h3> ");
          out.println("<ul>");
          out.print("<li> Раздел  :"+temp.get(1).toString()+"</li>");
          out.print("<li> Подраздел  :"+temp.get(2).toString()+"</li>");
          out.print("<li> Добавил  :"+temp.get(6).toString()+"</li>");
          out.print("<li> Версия  :"+temp.get(7).toString()+"</li>");
          out.print("<li> Дата  :"+temp.get(8).toString()+"</li>");
          out.println("</ul></li>");
          out.println("</ul>");
                }
          
                 
        %>    
          </h4> 
  </div>        
</div>	
        
        
</div>	  
	
	
</body>
</html>
