package greatthej.simplyteleport;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;

import net.fabricmc.loader.api.FabricLoader;

//make config file for custom help message, join message, repeating message, tick interval, and to turn each of these items on or off
public class Config {
    // turn on/off certain messages
    private boolean helpMessage_active;
    private boolean joinMessage_active;
    private boolean announcement_active;

    // announcement message repeat time (in seconds)
    private int announcement_repeatTime; // in seconds -> seconds*20 = tick time

    // messages
    private String helpMessage;
    private String joinMessage;
    private String announcement;

    // get methods
    public boolean gethelpMessage_active() {
        return this.helpMessage_active;
    }

    public boolean getjoinMessage_active() {
        return this.joinMessage_active;
    }

    public boolean announcement_active() {
        return this.announcement_active;
    }

    public int getAnnouncement_repeatTime() {
        return this.announcement_repeatTime;
    }

    public String gethelpMessage() {
        return this.helpMessage;
    }

    public String getjoinMessage() {
        return this.joinMessage;
    }

    public String getAnnouncement() {
        return this.announcement;
    }

    // set methods
    // is the set method
    // public int getPort() { return port; }
 
    //to string method
    @Override
    public String toString() {
      return String.format("{\n helpMessage_active=%s,\n joinMessage_active=%s,\n announcement_active=%s,\n announcement_repeatTime=%s,\n helpMessage=%s,\n this.joinMessage=%s,\n this.announcement=%s\n}",this.helpMessage_active,this.joinMessage_active,this.announcement_active,this.announcement_repeatTime,this.helpMessage,this.joinMessage,this.announcement);
    }

    public static void main(String[] args) {

        // TODO:
        // test config file method.
        // 1. Does it create one in the correct directory?
        // 2. Does it read (and not overwrite the file) if it already exists in the
        // correct directory?
        // 3. Does it succesffuly check that the file has been created on initialize
        // 4. Does it check if the file is in the correct format? How does it handle
        // errors/check if something is incorrect in the file? -> if incorrect, disable
        // that function.


        //the flow:
        //loadConfig
        //getConfig
        //reloadConfig?
        //checkFile(null, null);
    }

    // Constructors, Getters, and Setters
    public Config(boolean helpMessage_active, boolean joinMessage_active, boolean announcement_active,
            int announcement_repeatTime, String helpMessage, String joinMessage, String announcement) {

        // toggles messages on/off
        this.helpMessage_active = helpMessage_active;
        this.joinMessage_active = joinMessage_active;
        this.announcement_active = announcement_active;

        // announcement message trigger time
        this.announcement_repeatTime = announcement_repeatTime;

        // Messages
        this.helpMessage = helpMessage;
        this.joinMessage = joinMessage;
        this.announcement = announcement;

    }

    // Support Classes

    public static Config loadConfig() throws IOException {
        Path myfilepath = FabricLoader.getInstance().getConfigDir().resolve("SimplyTeleportConfig.json"); // ConfigFile
        String filename = myfilepath.toString();
        File config = new File(filename);

        // check and see if config already exits; creates default one if not.
        if (config.createNewFile()) {
            System.out.println("No config file detected for SimplyTeleport mod. Generating config file...");
            Config defaultConfig = initializeDefaultConfig(); //create file
            WriteFile(defaultConfig, filename);

            // check if file creation worked it worked
            Config testConfig = ReadFile(filename);
 
            if (defaultConfig == testConfig) { //send message if it worked
                System.out.print(
                        "Successfully created config file with defaults. Change this in the /Config directory of your mod files!");
                        return defaultConfig;
            }
        } else {
            System.out.println("File already exists. Loading config.");
            Config customConfig = ReadFile(filename);
            return customConfig;
        }
        return null;
    }

    // So for the purposes of this Config, we will just be reading in the values
    // from a JSON file. I will initialize a basic file though to start.
    public static Config initializeDefaultConfig() {
        Gson gson = new Gson();
        Config jsonconfig = new Config(true, true, true, 60 * 5, "This is our custom help menu. /help for regular.",
                "Welcome to the server!", "Type /helpw for our custom help menu!");
        return jsonconfig;
    }

    public static void WriteFile(Config jsonconfig, String filepath) {
        // 2. Initialize Gson (use setPrettyPrinting() to format it nicely)
        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        // 3. Write to the file
        try (FileWriter writer = new FileWriter(filepath)) {
            gson.toJson(jsonconfig, writer);
            System.out.println("JSON successfully written to file.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static Config ReadFile(String filepath) {
        Gson gson = new Gson();
        try (FileReader reader = new FileReader(filepath)) {

            // read from string
            //JsonObject jsonObject = JsonParser.parseReader(reader).getAsJsonObject();
            JsonObject jsonObject = JsonParser.parseReader(reader).getAsJsonObject();
            //TypeToken<Map<String, String>> mapType = new TypeToken<Map<String, String>>() {};
            Config newConfig = gson.fromJson(jsonObject, Config.class); // this is mainly for strings?
            System.out.println("JSON successfully Read from file.");
            return newConfig;
        } catch (Exception e) {
            System.err.println(e.getMessage()); //prints message for JSON exception
            e.printStackTrace(); //prints message for IO exception
            return null;
        }
    }

    public boolean checkFile(Config input_Config, String inputJSON){ //makes sure our config isn't null, or isn't missing any important values as null values
        if(this.helpMessage_active==false && this.helpMessage_active==false && this.helpMessage_active==false && this.announcement_repeatTime==0 && this.helpMessage==null && this.joinMessage==null && this.announcement==null){
            return false; //fully null config
        }
         
        if((this.helpMessage_active==true && this.helpMessage==null) || (this.joinMessage_active==true && this.joinMessage==null) || (this.announcement_active==true && this.announcement==null) || (this.announcement_active==true && this.announcement_repeatTime==0)){
            return false;
        }
        return true;
    }
    public static boolean checkFileTest(Config input_Config, String inputJSON) { //if a field is invalid or an error happens with the file, then the said field will default to a value
        //+Throw error for invalid {}?

        // From Map to JSON
        // Gson gsonb = new Gson();
        // Map<String, String> stringMapb = new LinkedHashMap<>();
        // String jsonb = gsonb.toJson(stringMapb);

        // From JSON to Map
        Gson gson = new Gson();
        //TypeToken<Map<String, String>> mapType = new TypeToken<Map<String, String>>() {};
        //String json = "{\"key\": \"value\"}";
        //Map<String, String> stringMap = gson.fromJson(inputJSON, Config.class);
        // Collection collection = new ArrayList();
        // collection.add("hello");
        // collection.add(5);
        // collection.add(true);
        // //Config def=initializeDefaultConfig();
        // collection.add(initializeDefaultConfig());
        // String json = gson.toJson(collection);
        // System.out.println("Using Gson.toJson() on a raw collection: " + json);
        // JsonArray array = JsonParser.parseString(json).getAsJsonArray();
        // String message = gson.fromJson(array.get(0), String.class);
        // int number = gson.fromJson(array.get(1), int.class);
        // boolean bool = gson.fromJson(array.get(2), Boolean.class);
        // Config test = gson.fromJson(array.get(3), Config.class);
        // System.out.printf("Using Gson.fromJson() to get: %s, %d, %b, \n%s", message, number, bool, test);


        HashMap<String, Object> a = new HashMap<String, Object>();
        a.put("England", "London");
        String jsonResult = gson.toJson(a);
        Config test = gson.fromJson(jsonResult, Config.class);
        System.out.println(test);
        
        String jsonString = "{\"name\": \"Alice\", \"age\": 25}";

        // Convert string to object
        //JsonObject obj = JsonParser.parseString(jsonString);
        JsonObject obja = JsonParser.parseString(jsonString).getAsJsonObject();
        Config testb = gson.fromJson(jsonResult, Config.class);
        System.out.println(testb);

        //found the answer, if the json is no good and you try to cast to config.class, it defaults to false/null/0
        // {
        // helpMessage_active=false,
        // joinMessage_active=false,
        // announcement_active=false,
        // announcement_repeatTime=0,
        // helpMessage=null,
        // this.joinMessage=null,
        // this.announcement=null
        // }

        // Deserialization
        // Note: For older Gson versions it is necessary to use `mapType.getType()` as
        // argument below,
        // this is however not type-safe and care must be taken to specify the correct
        // type for the local variable
        //Map<String, String> stringMap = gson.fromJson(inputJSON, mapType);
        // ==> stringMap is {key=value}

        // How to iterate through all the data in the gson object: customConfig?
        // can we iterate through it like an array in a for loop? or do I need to call
        // out each method with if statements and check it?
        // e.g. if(getAnnouncement_acitve == true | false) && if() " " " etc. etc.
        return true;
    }

}