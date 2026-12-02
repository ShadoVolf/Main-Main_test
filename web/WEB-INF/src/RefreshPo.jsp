<%-- 
    Document   : SendFilePo
    Created on : 28.11.2012, 13:47:15
    Author     : User
--%>
<?xml version="1.0" encoding="WINDOWS-1251" standalone="yes"?>
<%@page import="servlets.GetPo"%>
<%@page import="servlets.GetPoSubRazdel"%>
<%@page import="java.util.Vector"%>
<%@page import="servlets.GetPoRazdel"%>
<%@page contentType="text/html;charset=Windows-1251"%>
<!DOCTYPE html>
<html>
    <head>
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

function getSubRazdelPo() {
  createRequest();
  var Razdel = document.getElementById("Razdel").value;
  var url ="GetSubR?Razdel=" + escape(Razdel);
  request.open("GET", url, true);
  request.onreadystatechange = setArray;
  request.send(null);
  }
function getPo() {
  createRequest();
  var SubRazdel = document.getElementById("SubRazdel").value;
  var url ="GetPoR?Program=" + escape(SubRazdel);
  request.open("GET", url, true);
  request.onreadystatechange = setPoArray;
  request.send(null);
  }
  function getVersion() {
  createRequest();
  var Program = document.getElementById("Name").value;
  var url ="GetPoVersion?ProgramID=" + escape(Program);
  request.open("GET", url, true);
  request.onreadystatechange = setVersion;
  request.send(null);
  }

 function setArray()
 {
     
  if (request.readyState == 4){
      	  var response = request.responseText.split("|");
          var objSel = document.getElementById("SubRazdel");
          clearSelect(objSel);
          for(var i=0; i<response.length/2;i++){
           addOption(objSel,response[2*i+1],response[2*i]);   
          }
 
  }
 }
 
 function setPoArray()
 {
     
  if (request.readyState == 4){
      	  var response = request.responseText.split("|");
          var objSel = document.getElementById("Name");
          clearSelect(objSel);
          for(var i=0; i<response.length/2;i++){
           addOption(objSel,response[2*i+1],response[2*i]);   
          }
 
  }
 }
 function setVersion()
 {
     
  if (request.readyState == 4){
      document.getElementById("Version").value=request.responseText;
 
  }
 }
 
 
</script>
        <meta http-equiv="Content-Type" content="text/html; charset=Windows-1251">
        <title>Добавление новой программы</title>
    </head>
    
        
    <body text="#ffffff" bgcolor="#0000ff">
        <h1>
        Обновление программы
        </h1>
        <form action="RefreshFilesServlet" method="post" enctype="multipart/form-data">
          
            <h3>
             Раздел
            </h3>
            <br>
            <select name="Razdel" id="Razdel" onchange="getSubRazdelPo();" wight="50">
                    <% 
           GetPoRazdel temp1 = new GetPoRazdel();
            Vector rrvec = temp1.getRazdel();
          for (int i=0; i<rrvec.size();i++){
              Vector temp3=(Vector) rrvec.get(i);
              out.print("<option value="+temp3.get(0).toString()+">"+temp3.get(1).toString()+"</option>");
            }
          %>
            </select>
                        <br>
            <h3>
             Подраздел
            </h3>
            <br>
            <select name="SubRazdel"  id="SubRazdel" onclick="getPo();" wight="50">
                  <% 
           GetPoSubRazdel sub = new GetPoSubRazdel();
            Vector subvec = sub.getRazdel("1");
          for (int i=0; i<subvec.size();i++){
              Vector temp4=(Vector) subvec.get(i);
             
              out.print("<option value="+temp4.get(1).toString()+">"+temp4.get(2).toString()+"</option>");
            }
          %>
            </select>
                        <br>
              <h3>
             Название
            </h3>
             <select name="Name" id="Name" onclick="getVersion();" wight="50">
                       <% 
           GetPo po = new GetPo();
            Vector povec = po.get("1");
          for (int i=0; i<povec.size();i++){
              Vector temp5=(Vector) povec.get(i);
              out.print("<option value="+temp5.get(0).toString()+">"+temp5.get(3).toString()+"</option>");
            }
            String ver=po.getVersion("1");
          %>
            </select>
            <br>
            <h4>
             Версия
            </h4>       
            
            <input type="text" name="Version" id="Version" value="<%=ver%>" size="50" />            
                        
                        <br>

        <input name="data" type="file"><br>

        <input type="submit"><br>

    </form>

    </body>
</html>
