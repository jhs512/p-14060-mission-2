package com.back;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;
import java.util.*;
import java.io.*;
import java.nio.*;

import com.back.WiseSaying;


public class Main {
    private static final String BASE_PATH = "C:\\Users\\KIMHS\\Desktop\\devcourse\\db\\wiseSaying";


    public static String getJson(WiseSaying ws) {
        String obj = "{ " + "\n" +
                "\"id\": " + ws.getId() + " ,\n" +
                "\"content\": \"" + ws.getContent() + "\",\n" +
                "\"author\": \"" + ws.getAuthor() + "\"\n" +
                "}";
        return obj;
    }

    public static void fileWrite(File file, String content) {
        try {
            file.createNewFile();
            FileWriter fw = new FileWriter(file);
            fw.write(content);
            fw.flush();
            fw.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static WiseSaying getWiseSaying(int i) {
        String id = "";
        String content = "";
        String author = "";

        try {
            BufferedReader reader = new BufferedReader(new FileReader(BASE_PATH + "\\" + i +".json"));
            String line;
            while((line = reader.readLine()) != null) {
                if (line.startsWith("\"id\":")) {
                    id = line.split(":")[1].trim();
                    id = id.substring(0, id.length() - 1).trim();
                }
                if (line.startsWith("\"content\":")) {
                    content = line.split(":")[1].trim();
                    content = content.substring(1, content.length() - 2);
                }
                else if (line.startsWith("\"author\":")) {
                    author = line.split(":")[1].trim();
                    author = author.substring(1, author.length() - 1);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        WiseSaying wiseSaying = new WiseSaying(Integer.parseInt(id), content, author);
        return wiseSaying;
    }

    public static int getLastId() throws IOException {
        int lastId = 0;
        BufferedReader reader = new BufferedReader(new FileReader(BASE_PATH + "\\lastId.txt"));
        String str;
        while ((str = reader.readLine()) != null) {
            lastId = Integer.parseInt(str);
        }
        return lastId;
    }

    public static void main(String[] args) throws IOException {
        System.out.println("== 명언 앱 ==");
        Scanner sc = new Scanner(System.in);
        int lastId = 0;

        // 디렉토리 생성
        File dir = new File(BASE_PATH);
        if(!dir.exists()) {
            dir.mkdirs();
        }

        File lastIdFile = new File(BASE_PATH + "\\lastId.txt");
        boolean lastIdFileCreated = lastIdFile.createNewFile();

        if(!lastIdFileCreated) {
            // 파일 값 가져옴
            lastId = getLastId();
        }

        while(true) {
            System.out.print("명령) ");
            String cmd = sc.nextLine();

            if (cmd.equals("종료")) {
                sc.close();
                break;
            }

            else if (cmd.equals("등록")) {
                System.out.print("명언 : ");
                String content = sc.nextLine();
                System.out.print("작가 : ");
                String author = sc.nextLine();
                WiseSaying wiseSaying = new WiseSaying(++lastId, content, author);
                System.out.println(lastId + "번 명언이 등록되었습니다.");

                File file = new File(BASE_PATH + "\\" + lastId + ".json");
                // 파일 생성
                fileWrite(file, getJson(wiseSaying));

                File lastFile = new File(BASE_PATH + "\\lastId.txt");
                // lastIdFile에 lastId로 갱신
                fileWrite(lastFile, String.valueOf(lastId));
            }

            else if (cmd.equals("목록")) {
                System.out.println("번호 / 작가 / 명연");
                System.out.println("-----------------");
                for(int i = 1; i <= lastId; i++) {
                    File f = new File(BASE_PATH + "\\" + i +".json");
                    if(f.exists()) {
                        WiseSaying ws = getWiseSaying(i);
                        System.out.println( ws.getId() + " / " + ws.getAuthor() + " / " + ws.getContent());
                    }
                }
            }

            else if (cmd.startsWith("삭제?id=")) {
                int id = Integer.parseInt(cmd.substring(6));

                File file = new File(BASE_PATH + "\\" + id + ".json");
                if(file.exists()) {
                    if(file.delete()) {
                        System.out.println(id + "번 명언이 삭제되었습니다.");
                    }
                }
                else {
                    System.out.println(id + "번 명언이 존재하지 않습니다.");
                }
            }

            else if (cmd.startsWith("수정?id=")) {
                int id = Integer.parseInt(cmd.substring(6));
                File file = new File(BASE_PATH + "\\" + id + ".json");
                if(file.exists()) {
                    WiseSaying ws = getWiseSaying(id);
                    System.out.println("명언(기존) : " + ws.getContent());
                    System.out.print("명언 : ");
                    String newContent = sc.nextLine();
                    System.out.println("작가(기존) : " + ws.getAuthor());
                    System.out.print("작가 : ");
                    String newAuthor = sc.nextLine();

                    ws = new WiseSaying(id, newContent, newAuthor);

                    // 파일에 저장
                    fileWrite(file, getJson(ws));
                }
                else {
                    System.out.println(id + "번 명언이 존재하지 않습니다.");
                }
            }

            // 9단계 완성

            else if (cmd.equals("빌드")) {
                String result = "[ \n";
                for (int i = 1; i <= lastId; i++) {
                    File file = new File(BASE_PATH + "\\" + i + ".json");
                    if (file.exists()) {
                        WiseSaying ws = getWiseSaying(i);
                        String str = getJson(ws);
                        result += str + "\n";
                    }
                }
                result += "] \n";
                File f = new File(BASE_PATH + "\\" + "data.json");
                fileWrite(f, result);
            }
        }



    }
}