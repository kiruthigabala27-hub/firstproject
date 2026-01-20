package com.firstproject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

public class TeamUtils {

    public static void listTeamTree(TeamOuterClass.Team team){
        try{
            System.out.println("Team name :"+team.getTeamName());
            System.out.println("Team lead :"+team.getTeamLead());
            System.out.println("Team lead :"+team.getMemberList());
        }
        catch(Exception e){
            System.out.println(e);
        }
    }
    public static TeamOuterClass.Team createTeam(String name, List<UserOuterClass.User> userlist, UserOuterClass.User lead) {
        String id = UUID.randomUUID().toString();
        TeamOuterClass.Team team = TeamOuterClass.Team.newBuilder().setTeamId(id).setTeamName(name).setMembers(5).addAllMember(userlist).setTeamLead(lead).build();
        File dir = new File("/Users/bala-19058/IdeaProjects/ProtoBufProject/Team/" + id);
        dir.mkdirs();
        File file = new File(dir, "team.data");
        try (FileOutputStream fos = new FileOutputStream(file)) {
            team.writeTo(fos);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return team;
    }

    public static TeamOuterClass.Team readFilesInDirTeam(int id)  {
        Path dir = Paths.get("/Users/bala-19058/IdeaProjects/ProtoBufProject/player/"+id);
        TeamOuterClass.Team team = null;
        try (DirectoryStream<Path> files = Files.newDirectoryStream(dir, "*.data")) {
            for (Path file : files) {

                try (InputStream is = Files.newInputStream(file)) {
                    // Decide based on filename
                    if (file.getFileName().toString().equals("mapping.data")) {
                        team = UserTeamMappingOuterClass.UserTeamMapping.parseFrom(is).getTeam();
                    }
                    // else if (team.data) { ... }
                }
            }
        } catch (Exception e) {
            return null;
        }
        return team;
    }
}
