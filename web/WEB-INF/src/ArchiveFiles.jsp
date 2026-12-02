<%-- 
    Document   : Journal
    Created on : 03.12.2012, 11:43:33
    Author     : User
--%>
<%@page import="Admin.Servers.Servers"%>
<%@page import="Login.User"%>
<%@page import="servlets.Options.NPK2ServerConstants"%>
<%@page import="java.text.DecimalFormat"%>
<%@page import="servlets.GetMachineByID"%>
<%@page import="java.util.HashMap"%>
<%@page import="servlets.archive.ArchiveData"%>
<%@page import="servlets.psijournal.GetPsiMachine"%>
<%@page import="servlets.psijournal.GetBrakParameters"%>
<%@page import="servlets.psijournal.GetMSKRQ"%>
<%@page import="servlets.psijournal.GetPsiJournal"%>
<%@page import="servlets.psijournal.GetPsiDate"%>
<?xml version="1.0" encoding="WINDOWS-1251" standalone="yes"?>
<%@page import="servlets.GetSpcRq"%>
<%@page import="java.util.Vector"%>
<%@page contentType="text/html;charset=Windows-1251"%>
<%@page import="java.util.Date"%>
<%@page import="java.text.SimpleDateFormat"%>
<!DOCTYPE html>
<html>
    <head>
        
        
        <jsp:useBean id="archiveFiltr" class="servlets.archive.ArchiveFiltrBean" scope="application"/>
        
         <link href="default1.css" rel="stylesheet" type="text/css" />
        
        
        <link href="layout1.css" rel="stylesheet" type="text/css" />
        
        <link href="menu_long.css" rel="stylesheet" type="text/css" />
        <meta http-equiv="Content-Type" content="text/html; charset=Windows-1251">
                  <script language="JavaScript" type="text/javascript">
/*<![CDATA[*/
var request;
var lrequest;
function createRequest()
{
try {
    request = new XMLHttpRequest();
  } catch (trymicrosoft) {
    try {
      request = new ActiveXObject("Msxml2.XMLHTTP");
    } catch (othermicrosoft) {
      try {
        request = new ActiveXObject("Microsoft.XMLHTTP");
      } catch (failed) {
        request = false;
      }
    }
  }

  if (!request)
    alert("Error initializing XMLHttpRequest!");
}
function clearSelect(oListbox)
{
  for (var i=oListbox.options.length-1; i >= 0; i--)
  {
      oListbox.remove(i);
  }
}

function addOption (oListbox, text, value, isDefaultSelected, isSelected)
{
  var oOption = document.createElement("option");
  oOption.appendChild(document.createTextNode(text));
  oOption.setAttribute("value", value);

  if (isDefaultSelected) oOption.defaultSelected = true;
  else if (isSelected) oOption.selected = true;

  oListbox.appendChild(oOption);
}
 
function getMonth() {
  createRequest();
  var Year = document.getElementById("Year").value;
  var url ="GetDateArchive?Year=" + escape(Year)+"& Mounth=0";
  request.open("GET", url, true);
  request.onreadystatechange = setMonth;
  request.send(null);
  }
  function getDate() {
  createRequest();
  var Mounth = document.getElementById("Mounth").value;
  var Year = document.getElementById("Year").value;
  var url ="GetDateArchive?Year=" + escape(Year)+"&Mounth="+escape(Mounth);
  request.open("GET", url, true);
  request.onreadystatechange = setDate;
  request.send(null);
  }
 
 
  
  function setDate()
 {
     
  if (request.readyState == 4){
      	  var response = request.responseText.split("|");
          var objSel = document.getElementById("Date");
          clearSelect(objSel);
          addOption(objSel,"Все",0);
          for(var i=0; i<response.length;i++){
           addOption(objSel,response[i],response[i]);   
          }
 
  }
 } 
  function setMonth()
 {
     
  if (request.readyState == 4){
      	  var response = request.responseText.split("|");
          var objSel = document.getElementById("Mounth");
          clearSelect(objSel);
          addOption(objSel,"Все",0);
          for(var i=0; i<response.length;i++){
           addOption(objSel,response[i],response[i]);   
          }
 
  }
 } 

  function hide(){
       document.getElementById("filtr").style.display="none";

 }
 
 function addFiltr(){
   document.getElementById("filtr").style.display="";  
     
     
 }
window.onload = function () {
         document.getElementById("filtr").style.display="none";
    
            };
 
 
</script>
        <title>Файловый архив</title>
        
    </head>
    <body>
        <div align="center" >
		<h1>Архив измерительных файлов НПК-2</h1>
                <%!
        	String getFormattedDate ()
 	{
 	 	SimpleDateFormat sdf = new SimpleDateFormat ("dd.MM.yyyy hh:mm:ss");
 	 	return sdf.format (new Date ());
 	}
                
              %>
              <%
              User loginuser = (User)session.getAttribute("loginuser");
              %>
              
		<h2> Добро пожаловать: <%=loginuser.getFName()%>   <%=loginuser.getName()%>  <%=loginuser.getPName()%></h2><br>
                 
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
   //-->
</script>     
        </div>
     <br>       

     
 <div id="newmenu" align="center">
		 <ul id="nav">
    <li><a href="index.jsp">Главная</a></li>
    <li><a href="MeasureSelect?Select=1">Назад</a></li>
    <div id="lavalamp"></div>
</ul>
	</div>   
     <div id="ss" name="ss" align="center">
         <form name="filtr" action="ArchiveFiltr" method="POST" id="filtr">
            
            Дата  
             <select name="Date" id="Date">
                  <option value=0> Все</option>
                   <% 
          ArchiveData tempdate = new ArchiveData();
          /*
         Vector date = tempdate.getDate("0","0");
         out.print("<option value=0>Все</option>");
         for (int i=0; i<date.size();i++){
                out.print("<option value="+date.get(i).toString()+">"+date.get(i).toString()+"</option>");
            }*/
          %>   
             </select>
               
            Месяц
             <select name="Mounth" id="Mounth" onclick="getDate();">
                  <option value=0> Все</option>
                      <% /*
          
         Vector mounth = tempdate.getMonth("0");
         out.print("<option value=0>Все</option>");
          for (int i=0; i<mounth.size();i++){
                out.print("<option value="+mounth.get(i).toString()+">"+mounth.get(i).toString()+"</option>");
            }*/
          %> 
             </select>
            Год
             <select name="Year" id="Year" onchange="getMonth();">
                            <% 
         
         Vector year = tempdate.getYear();
         out.print("<option value=0>Все</option>");
          for (int i=0; i<year.size();i++){
                out.print("<option value="+year.get(i).toString()+">"+year.get(i).toString()+"</option>");
            }
          %> 
             </select>
           
            Установка
           <select name="Machine" id="Machine">
                             <% 
          GetPsiMachine tempmachine = new GetPsiMachine();
         Vector machine = tempmachine.get();
         out.print("<option value=0>Все</option>");
          for (int i=0; i<machine.size();i++){
              Vector temp1=(Vector) machine.get(i);
              out.print("<option value="+temp1.get(0).toString()+">"+temp1.get(1).toString()+"</option>");
            }
          %>  
                
           </select> 
           
           Сортировка
           <select name="Sort">
               <option value="ID">№</option>
               <option value="Name">Название</option>
               <option value="dater">Дата изменения</option>
               <option value="Machine">Установка</option>
               <option value="Size">Размер</option>

                
           </select>
             <input type="submit" value="Фильтр" name="Send" />
         </form>
        <br>
        <br>
        <br> 
        <%
       ArchiveData ar = new ArchiveData();
       HashMap<String,String> Filtr = new HashMap<String,String>();
       Filtr.put("Date", archiveFiltr.getDate());
       Filtr.put("Month", archiveFiltr.getMonth());
       Filtr.put("Year", archiveFiltr.getYear());
       Filtr.put("Machine", archiveFiltr.getMachine());
                    
       int PN=ar.getPageNumbers(Filtr);
       for (int i=0;i<PN;i++){
       out.println("<a href=MeasurePsiSelect?Psi=8&page="+String.valueOf(i+1)+">"+
               String.valueOf(i+1)+"</a>");
             }
         %>                             
        <br>
        <br>
        <br></br>

         <div id="ss1" align="center">

           <a class="a_demo_three" href="#" onclick="addFiltr();">
                          Фильтр  
                        </a>       
              <a>  &nbsp  </a>  
           <a class="a_demo_three1" href="#" onclick="hide();">
                          Скрыть  
                        </a>    
                  
                    <br> 
       <br>
                     <br> 
                     <br></br>
        
                                                                                                                    
                     
                     
        <table border="1" >
            <thead>
                <tr>
                    <th>№ </th>
                    <th>Название</th>
                    <th>Дата изменения</th>
                    <th>Размер КБ</th>
                    <th>Установка</th>
                    <th>Ссылка</th>
                </tr>
            </thead>
            <tbody>
              <%
                 HashMap tb = new HashMap();
                 tb.put("Date", archiveFiltr.getDate());
                 tb.put("Month", archiveFiltr.getMonth());
                 tb.put("Year", archiveFiltr.getYear());
                 tb.put("Machine", archiveFiltr.getMachine());
                 tb.put("Page", archiveFiltr.getPage());
                 tb.put("Sort", archiveFiltr.getSort());
                 DecimalFormat df =new DecimalFormat("0.0");
                 
                 Vector Data=ar.getTable(tb);
                   out.println("<tr>");
                 NPK2ServerConstants.set_SERVER_DIRECTORY();
                 for (int i=0;i<Data.size();i++){  
                         
                    HashMap jktemp = (HashMap)Data.get(i);
                    out.println("<td>"+jktemp.get("ID").toString()+"</td>"); 
                    out.println("<td>"+jktemp.get("Name").toString()+"</td>");  
                    out.println("<td>"+jktemp.get("dater").toString()+"</td>");
                    String size=String.valueOf(df.format(Double.valueOf(jktemp.get("Size").toString())/1024));
                    out.println("<td>"+size+"</td>");
                    out.println("<td>"+GetMachineByID.get(jktemp.get("Machine").toString()) +"</td>");
                    
                    String server_dyr = NPK2ServerConstants.get_SERVER_DIRECTORY().get("WEB_FILES_ARCHIVE").toString();
                    //server_dyr = server_dyr.replace("\\Archive", "").replaceAll("\\s{2,}", " ").trim();
                    String archive_dyr= jktemp.get("Path").toString().replace("//", "/");
                    //String archive_dyr= jktemp.get("Path").toString();
                    String path=server_dyr+archive_dyr+"/"+jktemp.get("Name").toString();
                    //path = 
                    out.println("<td> <a href="+path+">Скачать</td>");           
                    out.println("</tr>");                                        
                   }
                 
               %>                                                                
                                                                
              
            </tbody>
        </table>
 
        </div>  
       
     </div>
               
    </body>
    
</html>
