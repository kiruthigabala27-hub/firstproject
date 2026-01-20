package com.firstproject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class PlayerUtils {

    public static void populatePlayer(int id,String name,int matchesPlayed,int matchesWon,int manOfTheMatchbagged){
        UserOuterClass.Profile profile = UserOuterClass.Profile.newBuilder().setMatchesPlayed(matchesPlayed).setMatchesWon(matchesWon).setManOfTheMatchbagged(manOfTheMatchbagged).build();
        UserOuterClass.User userProto = UserOuterClass.User.newBuilder()
                .setId(id).setName(name).setProfile(profile).build();
        File dir = new File("/Users/bala-19058/IdeaProjects/ProtoBufProject/player/" + id);
        dir.mkdirs();
        File file = new File(dir, "user.data");  // use .data not .proto
        try (FileOutputStream fos = new FileOutputStream(file)) {
            userProto.writeTo(fos);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public static void addMapping(TeamOuterClass.Team team,int[] memberIds){
        for(int i=0 ;i<5;i++){
            UserTeamMappingOuterClass.UserTeamMapping userTeamMapping = UserTeamMappingOuterClass.UserTeamMapping.newBuilder().setTeam(team).setUserId(memberIds[i]).build();
            File dir = new File("/Users/bala-19058/IdeaProjects/ProtoBufProject/player/" + memberIds[i]);
            dir.mkdirs();
            File file = new File(dir, "mapping.data");  // use .data not .proto
            try (FileOutputStream fos = new FileOutputStream(file)) {
                userTeamMapping.writeTo(fos);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static UserOuterClass.User readFilesInDir(Path dir) throws IOException {
        UserOuterClass.User user = null;
        try (DirectoryStream<Path> files = Files.newDirectoryStream(dir, "*.data")) {
            for (Path file : files) {

                try (InputStream is = Files.newInputStream(file)) {
                    // Decide based on filename
                    if (file.getFileName().toString().equals("user.data")) {
                        user = UserOuterClass.User.parseFrom(is);
                    }
                    // else if (team.data) { ... }
                }
            }
        }
        return user;
    }
}
