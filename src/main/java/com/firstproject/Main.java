package com.firstproject;


import java.sql.*;
import java.util.*;

public class Main{

        public static void main(String[] args) {
            System.out.printf("Hello Foosballers! Welcome to the Foosball Auction \uD83C\uDF89\n" +
                    "Please register your name. Auctioneers will select players based on their profiles.\n" +
                    "If you’d like to register as an auctioneer and own a team, kindly follow the steps below.");

            while(true){
                boolean isPlayer = false;
                int user_id = -1;
                System.out.println("Press 1 to Register | 2 to Log in ");
                Scanner scanner = new Scanner(System.in);
                int request = scanner.nextInt();
                if(request == 1){
                    System.out.println("Are you an Auctioneer or a Player? ....Press A for Auctioneer, P for Player.");
                    String option = scanner.next();
                    System.out.println("Enter Email!");
                    String email = scanner.next();
                    String username = "";
                    if(!CommonUtils.userRegistered(email)){
                        System.out.println("Enter username!");
                         username = scanner.next();
                    }
                    else{
                        System.out.println("Email already exists. Returning to main menu...");
                        continue;
                    }
                    if(option.equalsIgnoreCase("A")){
                        System.out.println("Enter purse amount in L(Lakhs)!");
                        int purse = scanner.nextInt();
                        user_id = CommonUtils.populateUser(username,email,"A");

                        AuctioneerUtils.populateAuctioneer(user_id,username,purse);
                    }
                    else if(option.equalsIgnoreCase("P")){
                        System.out.println("Enter number of matches played!");
                        int numMatchPlayed = scanner.nextInt();
                        System.out.println("Enter number of matches won!");
                        int numMatchWon = scanner.nextInt();
                        System.out.println("How many times did you bag Man of the Match?");
                        int momMatches = scanner.nextInt();
                        user_id = CommonUtils.populateUser(username, email, "R");
                        PlayerUtils.populatePlayer(user_id,username,numMatchPlayed,numMatchWon,momMatches);
                        isPlayer = true;
                    }
                    else{
                        System.out.println("Enter valid inputs!");
                        continue;
                    }

                }
                else if(request == 2){
                    System.out.println("Enter username!");
                    String username = scanner.next();
                    String usertype = CommonUtils.userValidate(username);
                    user_id = CommonUtils.userid(username);
                    if(usertype.equalsIgnoreCase("Nil")){
                        System.out.println("Not a User!! Redirecting to main page");
                        continue;
                    }
                    else{
                        if(usertype.equalsIgnoreCase("R")){
                            isPlayer = true;
                        }
                        System.out.println("You have successfully logged in !");
                    }

                }
                else{
                    System.out.println("Not a valid input redirecting to Main menu ...");
                    continue;
                }
                while(true){
                if(!isPlayer){
                    System.out.println("1. Create Team\n" +
                            "2. View Team Tree\n" +
                            "3. Exit\n");
                    int auctioneerOption = scanner.nextInt();
                    if(auctioneerOption == 1){
                        System.out.println("Enter team name");
                        String name = scanner.next();
                        CommonUtils.listAllUserforselect();
                        System.out.println("Enter the user IDs one by one to add them to your team. A team can have a maximum of 5 members, including one substitute.");
                        int[] memberIds = new int[5];
                        List<UserOuterClass.User> teamMembersList = new ArrayList<>();
                        for(int i =0 ;i< 5;i++){
                            int position = i+1;
                            System.out.println("Enter "+position+" player of the team ...");
                            int memberId = scanner.nextInt();
                            memberIds[i] = memberId;
                            teamMembersList.add((UserOuterClass.User)CommonUtils.readDataFiles("/Users/bala-19058/IdeaProjects/ProtoBufProject/player",memberId,false).get(0));
                        }
                        System.out.println("Enter Team lead ID");
                        int lead = scanner.nextInt();
                        UserOuterClass.User user = (UserOuterClass.User)CommonUtils.readDataFiles("/Users/bala-19058/IdeaProjects/ProtoBufProject/player",lead,false).get(0);
                        TeamOuterClass.Team team = TeamUtils.createTeam(name,teamMembersList,user);
                        PlayerUtils.addMapping(team,memberIds);
                        AuctioneerUtils.updateAuctoinerTeam(((Auctioneer.auctioneer)CommonUtils.readDataFiles("/Users/bala-19058/IdeaProjects/ProtoBufProject/auctioneer",user_id,true).get(0)).toBuilder().setTeam(team).build(),"/Users/bala-19058/IdeaProjects/ProtoBufProject/auctioneer/"+user_id);
                        System.out.println("Your team "+name+" has been created successfully");
                    }
                    else if(auctioneerOption == 2) {
                        List<Object> objects = CommonUtils.readDataFiles("/Users/bala-19058/IdeaProjects/ProtoBufProject/auctioneer",user_id,true);
                        Auctioneer.auctioneer user = (Auctioneer.auctioneer)objects.get(0);
                        TeamOuterClass.Team team =  user.getTeam();
                        TeamUtils.listTeamTree(team);
                    }
                    else if(auctioneerOption == 3){
                        System.out.println("Signing out!!!");
                        break;
                    }
                    else {
                        break;
                    }
                }
                else {
                    System.out.println("1. View Profile\n" +
                            "2. View Team Tree\n" +
                            "3. Exit\n");
                    int playerOption = scanner.nextInt();
                    if(playerOption == 1){
                        List<Object> objects = CommonUtils.readDataFiles("/Users/bala-19058/IdeaProjects/ProtoBufProject/player",user_id,false);
                        UserOuterClass.User user = (UserOuterClass.User)objects.get(0);
                        System.out.println(user);
                    }
                    else if(playerOption == 2){
                        TeamOuterClass.Team team = TeamUtils.readFilesInDirTeam(user_id);
                        if(team!=null){
                            System.out.println(team);
                        }
                        else {
                            System.out.println("User does not belong to any team , wait for the auction to complete.");
                        }

                    }
                    else{
                        System.out.println("Redirecting to main page !!");
                        break;
                    }

                }
                }
            }


        }
}
