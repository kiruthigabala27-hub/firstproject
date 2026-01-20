package com.firstproject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class AuctioneerUtils {

    public static void populateAuctioneer(int id,String name,int purse){
        Auctioneer.auctioneer auctioneer = Auctioneer.auctioneer.newBuilder().setId(id).setName(name).setPurse(purse).build();
        File dir = new File("/Users/bala-19058/IdeaProjects/ProtoBufProject/auctioneer/" + id);
        dir.mkdirs();
        File file = new File(dir, "user.data");  // use .data not .proto

        try (FileOutputStream fos = new FileOutputStream(file)) {
            auctioneer.writeTo(fos);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void updateAuctoinerTeam(Auctioneer.auctioneer auctioneer,String path){

        File dir = new File(path);
        dir.mkdirs();
        File file = new File(dir, "user.data");  // use .data not .proto
        try (FileOutputStream fos = new FileOutputStream(file)) {
            auctioneer.writeTo(fos);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static Auctioneer.auctioneer readFilesInDirAuctioneer(Path dir) throws IOException {
        Auctioneer.auctioneer user = null;
        try (DirectoryStream<Path> files = Files.newDirectoryStream(dir, "*.data")) {
            for (Path file : files) {

                try (InputStream is = Files.newInputStream(file)) {
                    // Decide based on filename
                    if (file.getFileName().toString().equals("user.data")) {
                        user = Auctioneer.auctioneer.parseFrom(is);
                    }
                    // else if (team.data) { ... }
                }
            }
        }
        return user;
    }
}
