package greatthej.simplyteleport;

import java.util.ArrayList;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import com.google.gson.GsonBuilder;

//make config file for custom help message, join message, repeating message, tick interval, and to turn each of these items on or off
public class Config {
    //turn on/off certain messages
    private boolean helpMessage_active;
    private boolean joinMessage_active;
    private boolean announcement_active;

    //announcement message repeat time (in seconds)
    private int announcement_repeatTime; //in seconds -> seconds*20 = tick time

    //messages
    private String helpMessage;
    private String joinMessage;
    private String announcement;


    //get methods
    public boolean gethelpMessage_active() { return helpMessage_active; }
    public boolean getjoinMessage_active() { return joinMessage_active; }
    public boolean announcement_active() { return announcement_active; }

    public int getAnnouncement_repeatTime() { return announcement_repeatTime; }

    public String gethelpMessage() { return helpMessage; }
    public String getjoinMessage() { return joinMessage; }
    public String getAnnouncement() { return announcement; }

    //set methods
    //is the set method
    //public int getPort() { return port; }
    public static void main(String[] args){


        //Write if no file exists
        var json_out=initializeFile();
        WriteFile(json_out);

        /// Read - is this basically our set methods?
        var json_in=ReadFile();
        System.out.println(json_in.getAnnouncement());
       // System.out.println(json_in.get("announcement").getAsString());
    }
    // Constructors, Getters, and Setters
    public Config(boolean helpMessage_active, boolean joinMessage_active, boolean announcement_active, int announcement_repeatTime, String helpMessage, String joinMessage, String announcement) {

        //toggles messages on/off 
        this.helpMessage_active = helpMessage_active;
        this.joinMessage_active = joinMessage_active;
        this.announcement_active = announcement_active;

        //announcement message trigger time
        this.announcement_repeatTime = announcement_repeatTime;
        
        //Messages
        this.helpMessage = helpMessage;
        this.joinMessage = joinMessage;
        this.announcement = announcement;
    }


    // So for the purposes of this Config, we will just be reading in the values from a JSON file. I will initialize a basic file though to start.
    public static Config initializeFile() {
        Gson gson = new Gson();
        Config jsonconfig = new Config(true, true, true, 60*5, "This is our custom help menu. /help for regular.", "Welcome to the server!","Type /helpw for our custom help menu!");
        return jsonconfig;
    }

    public ArrayList<Object> readFile() {
        Gson gson = new Gson();

        //for each line
        //place String into array 
        

        //make "true"=true, serialize each line

        return null;
    }
    public Object ToJson(String jsonString) {  //talkes in string in the fashion
        Gson gson = new Gson();
        Config a = gson.fromJson(jsonString, Config.class); //creates json file, 
        //write to Json
        
        return a; //Return type JSON?
    }

    public static void WriteFile(Config jsonconfig) {
        // 2. Initialize Gson (use setPrettyPrinting() to format it nicely)
        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        // 3. Write to the file
        try (FileWriter writer = new FileWriter("data.json")) {
            gson.toJson(jsonconfig, writer);
            System.out.println("JSON successfully written to file.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static Config ReadFile() {
        Gson gson = new Gson();
        try (FileReader reader = new FileReader("data.json")) { 

            //read from string
            JsonObject jsonObject = JsonParser.parseReader(reader).getAsJsonObject();
            Config newConfig = gson.fromJson(jsonObject, Config.class); //this is mainly for strings?
            System.out.println("JSON successfully Read from file.");
            return newConfig;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
        // try (BufferedReader reader = new BufferedReader(new FileReader("data.json"))) { //Path.of("data.json")) //FileReader reader = new FileReader("data.json")

        //     //read from string
        //     Config newConfig = gson.fromJson(reader.toString(), Config.class);
        //     //Reader
        //     //readAllAsString
        //     System.out.println("JSON successfully Read from file.");
        // } catch (IOException e) {
        //     e.printStackTrace();
        // }
    }


}