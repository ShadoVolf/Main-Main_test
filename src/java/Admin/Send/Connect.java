/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Admin.Send;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;

/**
 *
 * @author dima
 */
public class Connect {
    
     public static URLConnection Connect(String servlet,String Host,Integer Port)
		throws MalformedURLException, IOException {

		String servletpath="/Main/"+servlet;
                URL urlServlet = new URL("http",Host,Port,servletpath);
		URLConnection con = urlServlet.openConnection();

		
		con.setDoInput(true);
		con.setDoOutput(true);
		con.setUseCaches(false);
		con.setRequestProperty(
			"Content-Type",
			"application/x-java-serialized-object");

		
		return con;
	}    
     
     
}
