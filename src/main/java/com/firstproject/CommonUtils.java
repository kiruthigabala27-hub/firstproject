package com.firstproject;

import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class CommonUtils {

    private static Connection getConnection() {
        Connection con = null;
        try {
            String url = "jdbc:mysql://localhost:3306/fooseballauction";
            String username = "root";
            String password = ""; // empty
            con = DriverManager.getConnection(url, username, password);
        }
        catch (Exception e){
            System.out.println(e);
        }
        return con;
    }

    public static boolean userRegistered(String mail) {
        Connection con = getConnection();
        try {
            String sql = "SELECT 1 FROM UserData WHERE email = ? LIMIT 1";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, mail);

            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public static String userValidate(String userName) {
        Connection con = getConnection();
        try {
            String sql = "SELECT * FROM UserData WHERE name = ? LIMIT 1";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, userName);

            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getString("user_type");
        } catch (Exception e) {
            System.out.println("Not a valid user !!");
        }
        return "Nil";
    }
    public static int userid(String userName) {
        Connection con = getConnection();
        try {
            String sql = "SELECT * FROM UserData WHERE name = ? LIMIT 1";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, userName);

            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt("id");
        } catch (Exception e) {
            System.out.println("Not a valid user !!");
        }
        return -1;
    }


    public static int populateUser( String name,String mail,String userType)  {
        Connection connection = getConnection();
        String sql = "INSERT INTO UserData (name, email,user_type) VALUES (?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, name);
            ps.setString(2, mail);
            ps.setString(3, userType);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        catch(Exception e){
            System.out.println(e);
        }
        return 0;
    }

    public static void listAllUserforselect(){
        try{
            List<UserOuterClass.User> listOfUsers =readDataFiles("/Users/bala-19058/IdeaProjects/ProtoBufProject/player",null,false);
            System.out.println("Listing the Users to add in your team.");
            Iterator itr = listOfUsers.iterator();
            while(itr.hasNext()){
                UserOuterClass.User user = (UserOuterClass.User) itr.next();
                System.out.println("username :"+user.getName()+", userid :"+user.getId()+" user profile :- "+"Matches played - "+user.getProfile().getMatchesPlayed()+" Matches won - "+user.getProfile().getMatchesWon()+" Mom in matches -"+user.getProfile().getManOfTheMatchbagged());
            }
        }
        catch(Exception e){
            System.out.println(e);
        }
    }

    public static List readDataFiles(String baseDir, Integer id,boolean isAuctioner) {
        Path root = Paths.get(baseDir);
        List<UserOuterClass.User> listOfUsers = new ArrayList<>();
        List<Auctioneer.auctioneer> listOfauctioner = new ArrayList<>();
        try {
            if (id != null) {
                // Case 1: specific folder
                Path dir = root.resolve(String.valueOf(id));
                if(isAuctioner){listOfauctioner.add( AuctioneerUtils.readFilesInDirAuctioneer(dir));}
                else {listOfUsers.add( PlayerUtils.readFilesInDir(dir));}
            } else {
                // Case 2: iterate all folders
                try (DirectoryStream<Path> dirs = Files.newDirectoryStream(root)) {

                    for (Path dir : dirs) {
                        if (Files.isDirectory(dir)) {
                            if(isAuctioner){listOfauctioner.add( AuctioneerUtils.readFilesInDirAuctioneer(dir));}
                            else {listOfUsers.add( PlayerUtils.readFilesInDir(dir));}

                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if(isAuctioner){
            return listOfauctioner;
        }
        return listOfUsers;
    }

}
