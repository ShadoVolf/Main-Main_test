<%-- 
    Document   : Ugol
    Created on : 01.11.2013, 14:09:33
    Author     : User
--%>
<%@page import="servlets.Ugol.GetUgolKleiData"%>
<%@page import="servlets.Ugol.GetUgolKorpusData"%>
<%@page import="servlets.Ugol.GetUgolOsnData"%>
<%@page import="servlets.Ugol.GetUgolParamData"%>
<%@page import="servlets.Ugol.GetUgolDate"%>
<%@page import="servlets.Ugol.GetUgolPageNumber"%>
<%@page import="servlets.Ugol.GetUgolTable"%>
<%@page import="java.util.HashMap"%>
<%@page import="Login.User"%>
<?xml version="1.0" encoding="WINDOWS-1251" standalone="yes"?>
<%@page import="servlets.GetSpcRq"%>
<%@page import="java.util.Vector"%>
<%@page contentType="text/html;charset=Windows-1251"%>
<%@page import="java.util.Date"%>
<%@page import="java.text.SimpleDateFormat"%>
<!DOCTYPE html>
<html>
    <head>
        
        
        <jsp:useBean id="psiugol" class="servlets.Ugol.PsiUgolBean" scope="application"/>
        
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

function getType() {
  createRequest();
  var Type = document.getElementById("Type").value;
  var url ="GetSpcRQ?Type=" + escape(Type);
  request.open("GET", url, true);
  request.onreadystatechange = setSpc;
  request.send(null);
  }

 
  
function getYear() {
  createRequest();
  var Year = document.getElementById("Year").value;
  var url ="GetUgolDateServlet?Year=" + escape(Year)+"& Mounth=0";
  request.open("GET", url, true);
  request.onreadystatechange = setMounth;
  request.send(null);
  }
  function getMounth() {
  createRequest();
  var Mounth = document.getElementById("Mounth").value;
  var Year = document.getElementById("Year").value;
  var url ="GetUgolDateServlet??Year=" + escape(Year)+"&Mounth="+escape(Mounth);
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
  function setMounth()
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
 function setSpc()
 {
     
  if (request.readyState == 4){
      	  var response = request.responseText.split("|");
          var objSel = document.getElementById("Spc");
          clearSelect(objSel);
          addOption(objSel,"Все",0);
          for(var i=0; i<response.length/2;i++){
           addOption(objSel,response[2*i+1],response[2*i]);   
          }
 
  }
 }

 
 function create( name, attributes ) {
  var el = document.createElement( name );
  if ( typeof attributes == 'object' ) {
    for ( var i in attributes ) {
      el.setAttribute( i, attributes[i] );

      if ( i.toLowerCase() == 'class' ) {
        el.className = attributes[i];  // for IE compatibility

      } else if ( i.toLowerCase() == 'style' ) {
        el.style.cssText = attributes[i]; // for IE compatibility
      }
    }
  }
  for ( var i = 2; i<arguments.length; i++ ) {
    var val = arguments[i];
    if ( typeof val == 'string' ) { val = document.createTextNode( val ) };
    el.appendChild( val );
  }
  return el;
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
        <title>Таблица контроля угла среза</title>
        
    </head>
    <body link="EE5C42" vlink="#912CEE" alink="#FFE1FF">
        <div align="center" >
		<h1>БД НПК-2</h1>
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
    <li><a href="MeasurePsiSelect?Psi=7">Температуры</a></li>
    <li><a href="MeasurePsiSelect?Psi=8">Файловый архив</a></li>
    <li><a href="#">Спецификации</a></li>
    <li><a href="psiChanges.jsp">Изменения</a></li>
    <li><a href="MeasureSelect?Select=1">Назад</a></li>
    <div id="lavalamp"></div>
</ul>
	</div>   
     <div id="ss" name="ss" align="center">
         <form name="filtr" action="PsiUgolFiltr" method="POST" id="filtr" style="display:none">
                        
            
            Дата  
             <select name="Date" id="Date">
                 <option value=0>Все</option>
             </select>
                
            Месяц
             <select name="Mounth" id="Mounth" onclick="getMounth();">
                <option value=0> Все</option>
             </select>
            Год
             <select name="Year" id="Year" onchange="getYear();">
         <% 
         GetUgolDate tempy = new GetUgolDate ();
         Vector year = tempy.getYear();
         out.print("<option value=0>Все</option>");
         for (int i=0; i<year.size();i++){
                out.print("<option value="+year.get(i).toString()+">"+year.get(i).toString()+"</option>");
            }

          %> 
             </select>
            Тип резонатора
             <select name="Type" id="Type" onchange="getType();">
                       <% 
          GetTypeRq tempf = new GetTypeRq();
         Vector type = tempf.getType();
         out.print("<option value=0>Все</option>");
          for (int i=0; i<type.size();i++){
              Vector temp1=(Vector) type.get(i);
              out.print("<option value="+temp1.get(0).toString()+">"+temp1.get(1).toString()+"</option>");
            }
          %>   
             </select>
            Спецификация
             <select name="Spc" id="Spc">
               <option value=0> Все</option>
             </select>
             <br></br>
           Угол 2 поворота
             <select name="Ugol" id="Ugol">
              <% 
         GetUgolParamData tempUgol = new GetUgolParamData ();
         Vector ugoldata = tempUgol.get("Ugol2");
         out.print("<option value=0>Все</option>");
         for (int i=0; i<ugoldata.size();i++){
             if (ugoldata.get(i)!=null){
                out.print("<option value="+ugoldata.get(i).toString()+">"+ugoldata.get(i).toString()+"</option>");
                               }
            }

          %> 
             </select>
           Держатель
             <select name="Der" id="Der">
             <% 
         GetUgolOsnData tempOsn = new GetUgolOsnData ();
         Vector osndata = tempOsn.get();
         out.print("<option value=0>Все</option>");
         for (int i=0; i<osndata.size();i++){
             HashMap te = (HashMap)osndata.get(i);
             if (te.get("Код") !=null & te.get("Строка")!=null){
                out.print("<option value="+te.get("Код").toString()+">"+te.get("Строка").toString()+"</option>");
                               }
            }

          %> 
             </select> 
           Корпус
             <select name="Korp" id="Korp">
                
             <% 
         GetUgolKorpusData tempKorp = new GetUgolKorpusData ();
         Vector korpdata = tempKorp.get();
         out.print("<option value=0>Все</option>");
         for (int i=0; i<korpdata.size();i++){
             HashMap te = (HashMap)korpdata.get(i);
             if (te.get("Код") !=null & te.get("Строка")!=null){
                out.print("<option value="+te.get("Код").toString()+">"+te.get("Строка").toString()+"</option>");
                               }
            }

          %> 
             </select>
                Клей
             <select name="Klei" id="Klei">
               <% 
         GetUgolKleiData tempKlei = new GetUgolKleiData ();
         Vector kleidata = tempKlei.get();
         out.print("<option value=0>Все</option>");
         for (int i=0; i<kleidata.size();i++){
             HashMap te = (HashMap)kleidata.get(i);
             if (te.get("Код") !=null & te.get("Строка")!=null){
                out.print("<option value="+te.get("Код").toString()+">"+te.get("Строка").toString()+"</option>");
                               }
            }

          %> 
             </select>
           Заявка
             <select name="Zav" id="Zav">
                     <% 
         Vector Zdata = tempUgol.get("Zaiavka");
         out.print("<option value=0>Все</option>");
         for (int i=0; i<Zdata.size();i++){
               if (Zdata.get(i)!=null){
                out.print("<option value="+Zdata.get(i).toString()+">"+Zdata.get(i).toString()+"</option>");
                               }
            }

          %> 
             </select>
           Конверт
             <select name="Kon" id="Kon">
                  <% 
         Vector kondata = tempUgol.get("Konvert");
         out.print("<option value=0>Все</option>");
         for (int i=0; i<kondata.size();i++){
             if (kondata.get(i)!=null){
                out.print("<option value="+kondata.get(i).toString()+">"+kondata.get(i).toString()+"</option>");
                               }
            }

          %> 
             </select>
           Размер электрода
             <select name="EL" id="EL">
                    <% 
         Vector ELdata = tempUgol.get("Electrod");
         out.print("<option value=0>Все</option>");
         for (int i=0; i<ELdata.size();i++){
             if (ELdata.get(i)!=null){
                out.print("<option value="+ELdata.get(i).toString()+">"+ELdata.get(i).toString()+"</option>");
                               }
            }

          %> 
             </select>
           Толщина электрода
             <select name="ELW" id="ELW">
                    <% 
         Vector ELWdata = tempUgol.get("ElectrodW");
         out.print("<option value=0>Все</option>");
         for (int i=0; i<ELWdata.size();i++){
              if (ELWdata.get(i)!=null){
                out.print("<option value="+ELWdata.get(i).toString()+">"+ELWdata.get(i).toString()+"</option>");
                               }
            }

          %> 
             </select>
           <br></br>
           Сортировка
           <select name="Sort">
               <option value="ID">№</option>
               <option value="MSK">МСК</option>
               <option value="Dater">Число</option>
               <option value="yearrr">Год</option>
               <option value="mounth">Месяц</option>
               <option value="Spc">Спецификация</option>
               <option value="Ugol">Угол среза</option>
               <option value="Osnovanie">Держатель</option>
               <option value="Korpus">Корпус</option>
               <option value="Konvert">Конверт</option>
               <option value="Zaiavka">Заявка</option> 
           </select>

             <input type="submit" value="Фильтр" name="Send" />
         </form>
          Страницы 
          <br/>
           <%
        GetUgolPageNumber ar = new GetUgolPageNumber();
       HashMap<String,String> Filtr = new HashMap<String,String>();
       Filtr.put("Daterr", psiugol.getDate());
       Filtr.put("mounth", psiugol.getMounth());
       Filtr.put("yearrr", psiugol.getYear());
       Filtr.put("Spc", psiugol.getSpc());
       Filtr.put("Ugol2", psiugol.getUgol());
       Filtr.put("Zaiavka", psiugol.getZaiavka());
       Filtr.put("Konvert", psiugol.getKonvert()); 
       Filtr.put("Korpus", psiugol.getKorpus());
       Filtr.put("Osnovanie", psiugol.getOsnovanie());
       Filtr.put("Type", psiugol.getType());     
       int PN=ar.getPageNumbers(Filtr);
       for (int i=0;i<PN;i++){
       out.println("<a href=MeasurePsiSelect?Psi=6&page="+String.valueOf(i+1)+">"+
               String.valueOf(i+1)+"</a>");
             }

         %> 
        <br>
        <div id="ss1" align="center">
             </br>
          <a class="a_demo_three" href="#" onclick="">
                          Поиск 
                        </a>  
            <a>  &nbsp  </a>
           <a class="a_demo_three1" href="#" onclick="addFiltr()">
                          Фильтр 
                        </a>      
             <a>  &nbsp  </a>
           <a class="a_demo_three2" href="#" onclick="hide();">
                          Скрыть 
                        </a>       
              
                  
                    <br> 
                    <br>   
                    <br>  
  
        <table border="1" >
            <thead>
                 <tr>
            
                    <th>№ </th>
                    <th>МСК Резонатора</th>
                    <th>Спецификация </th>
                     <th>Дата </th>
                    <th>Угол 2 поворота [Допуск]    </th> 
                    <th>Угол 2 поворота [Допуск]    </th>
                    <th>Заявка</th>
                    <th>Конверт</th>
                    <th>Дата конверта </th>
                    
                    <th>Размер электрода</th>
                    <th>Толщина электрода</th>
                    
                    <th>Клей</th>
                    <th>Держатель</th>
                    
                   <th>Выход годных в % </th>
                    <th>Fmax[Tmax]</th>
                    <th>Fmin[Tmin]</th>
                    <th>Fptp[TurnOver]</th>
                    <th>Удалить </th>
                    </tr>
               
            </thead>
            <tbody>
                <%
                GetUgolTable ugol = new GetUgolTable();
                 HashMap tb = new HashMap();
                 tb.put("Daterr", psiugol.getDate());
                 tb.put("mounth", psiugol.getMounth());
                 tb.put("yearrr", psiugol.getYear());
                 tb.put("Page", psiugol.getPage());
                 tb.put("Spc", psiugol.getSpc());
                 tb.put("Sort", psiugol.getSort());
                 tb.put("Ugol2", psiugol.getUgol());
                 tb.put("Zaiavka", psiugol.getZaiavka());
                 tb.put("Konvert", psiugol.getKonvert()); 
                 tb.put("Korpus", psiugol.getKorpus());
                 tb.put("Osnovanie", psiugol.getOsnovanie()); 
                 Filtr.put("Type", psiugol.getType()); 
                 Vector jdata=ugol.getTable(tb);                                                                   
                   for (int i=0;i<jdata.size();i++){
                    out.println("<tr>");
                    Vector jtemp = (Vector)jdata.get(i);
                    out.println("<td>"+jtemp.get(0)+"</td>"); 
                    out.println("<td>"+jtemp.get(1)+"</td>"); 
                    out.println("<td>"+jtemp.get(2)+"</td>"); 
                    out.println("<td>"+jtemp.get(3)+"</td>");
                    
                    out.println("<td>"+jtemp.get(4)+"</td>");
                    out.println("<td>"+jtemp.get(5)+"</td>"); 
                    out.println("<td>"+jtemp.get(6)+"</td>"); 
                    out.println("<td>"+jtemp.get(7)+"</td>");
                    out.println("<td>"+jtemp.get(8)+"</td>");
                    
                    out.println("<td>"+jtemp.get(9)+"</td>"); 
                    out.println("<td>"+jtemp.get(10)+"</td>");
                    
                    out.println("<td>"+jtemp.get(11)+"</td>"); 
                    out.println("<td>"+jtemp.get(12)+"</td>");
                   
                    out.println("<td>"+jtemp.get(14)+"</td>");
                    out.println("<td>"+jtemp.get(15)+"</td>"); 
                    out.println("<td>"+jtemp.get(16)+"</td>");
                    out.println("<td>"+jtemp.get(17)+"</td>");
                     
                    out.println("<td> <a href=DeleteUgolRow?ID="+jtemp.get(0)+">Удалить</td>");
                
                    
                    out.println("</tr>");                                        
                   }
             
               %>                                                                
              
            </tbody>
        </table>
                   <br> 
                   </div> 
     </div>
               
    </body>
    
</html>

