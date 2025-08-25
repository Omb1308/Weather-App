package MyPackage;
import jakarta.servlet.ServletException;

//import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.sql.Date;
import java.util.Scanner;

import com.google.gson.Gson;
import com.google.gson.JsonObject;


public class MyServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
    public MyServlet() {
        super();
        
    }
	protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		
		res.getWriter().append("Served at: ").append(req.getContextPath());
	}

	
	 
	protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
	
		
		//API setup
		String apiKey="7be5deb01ae80cb58ca9e565c6518a18";
		
	 String city=req.getParameter("city");
	 
	 //String apiUrl="https://api.openweathermap.org/data/2.5/weather?q="+city+"&appid="+apiKey;
	 String apiUrl = "https://api.openweathermap.org/data/2.5/weather?q="+city + "&appid=" +apiKey;
	
	 //API INTEGERATION
	 URL url=new URL(apiUrl);
		HttpURLConnection connection=(HttpURLConnection ) url.openConnection();
		connection.setRequestMethod("GET");
		
		//READING DATA FROM NETWORK
		 InputStream inputStream = connection.getInputStream();
         InputStreamReader reader = new InputStreamReader(inputStream);
         
         //want to store string 
         StringBuilder responseContent = new StringBuilder();
         
         
         Scanner scanner = new Scanner(reader);
         
         
         while (scanner.hasNext()) {
             responseContent.append(scanner.nextLine());
         }
         
         // System.out.println(responseContent);
         scanner.close();
         
         // Parse the JSON response to extract temperature, date, and humidity
         Gson gson = new Gson();
         JsonObject jsonObject = gson.fromJson(responseContent.toString(), JsonObject.class);
         
         System.out.println(jsonObject);
         
         //Date & Time
         long dateTimestamp = jsonObject.get("dt").getAsLong() * 1000;
         String date = new Date(dateTimestamp).toString();
         
         //Temperature
         double temperatureKelvin = jsonObject.getAsJsonObject("main").get("temp").getAsDouble();
         int temperatureCelsius = (int) (temperatureKelvin - 273.15);
        
         //Humidity
         int humidity = jsonObject.getAsJsonObject("main").get("humidity").getAsInt();
         
         //Wind Speed
         double windSpeed = jsonObject.getAsJsonObject("wind").get("speed").getAsDouble();
         
         //Weather Condition
         String weatherCondition = jsonObject.getAsJsonArray("weather").get(0).getAsJsonObject().get("main").getAsString();
         
         
         // Set the data as request attributes (for sending to the jsp page)
         req.setAttribute("date", date);
         req.setAttribute("city", city);
         req.setAttribute("temperature", temperatureCelsius);
         req.setAttribute("weatherCondition", weatherCondition); 
         req.setAttribute("humidity", humidity);    
         req.setAttribute("windSpeed", windSpeed);
         req.setAttribute("weatherData", responseContent.toString());
         
         connection.disconnect();
         
         // Forward the request to the weather.jsp page for rendering
         req.getRequestDispatcher("index.jsp").forward(req, res);
	}

}
