/*
 * 시작일 : 25.11.03
 * 수정 : (25.11.04) 기존 arraylist로 관리하던 것을 json을 통해 파일로 저장되게 함
 *                   등록, 목록부분 변경(명언게시판 9단계)
 *                   요구사항5 역순출력(못보고 넘어감)
 *        (25.11.05) 빌드 부분 구현
 *                   처음 시작할때 LastId 파일이 없을 시 초기값을 0으로 변경
 * */
package com.back;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Scanner;
import java.io.IOException;

import org.json.JSONObject;

public class Main {
    static void main() throws IOException {
        System.out.println("== 명언 앱 ==");
        Scanner sc = new Scanner(System.in);
        Path LastIdPath = Path.of("db/wiseSaying/lastId.txt");
        int LastId = 0;
        if (Files.exists(LastIdPath)) {   // 파일이 있으면 읽어서 숫자로 변환
            String text = Files.readString(LastIdPath, StandardCharsets.UTF_8);
            LastId = Integer.parseInt(text.trim());
        }

        JSONObject json = new JSONObject();

        while(true){
            System.out.print("명령) ");
            String cmd = sc.nextLine().trim();   //trim()앞뒤 공백 무시함

            if (cmd.equals("종료")) break;
            else if(cmd.equals("등록")){
                LastId += 1;
                Path path = Path.of("db/wiseSaying/" + LastId + ".json");  //cnt마다의 파일 생성
                json.put("id", LastId);

                System.out.print("명언 : ");
                String content = sc.nextLine();
                json.put("content", content);

                System.out.print("작가 : ");
                String author = sc.nextLine();
                json.put("author", author);

                System.out.println(LastId+"번 명언이 등록되었습니다.");

                //wiseSayings.add(new WiseSaying(cnt, content, author));
                Files.createDirectories(path.getParent());  //폴더 없는 경우 생성
                Files.writeString(path, json.toString(4), StandardCharsets.UTF_8);  //파일저장

                //마지막 번호 저장
                Files.createDirectories(LastIdPath.getParent());
                Files.writeString(LastIdPath, String.valueOf(LastId), StandardCharsets.UTF_8);
            }
            else if(cmd.equals("목록")){
                System.out.println("번호/ 작가 / 명언");
                System.out.println(("---------------------"));

                for (int i = LastId; i > 0; i--) {
                    Path path = Path.of("db/wiseSaying/"+ i + ".json");
                    if (Files.notExists(path)) continue;

                    String obj = Files.readString(path, StandardCharsets.UTF_8);
                    JSONObject readJson = new JSONObject(obj);

                    int id = readJson.getInt("id");
                    String content = readJson.getString("content");
                    String author = readJson.getString("author");

                    System.out.println( id + " / " +  author + " / " + content);

                }
            }
            else if(cmd.startsWith("삭제?id=")){
                int targetId = Integer.parseInt(cmd.substring(cmd.indexOf("?id=") + 4));
                Path path = Path.of("db/wiseSaying/" + targetId + ".json");

                if (Files.exists(path)){
                    Files.delete(path);
                    System.out.println(targetId + "번 명언이 삭제되었습니다.");
                }
                else{
                    System.out.println(targetId + "번 명언은 존재하지 않습니다.");
                }
            }
            else if(cmd.startsWith("수정?id=")){
                int targetId = Integer.parseInt(cmd.substring(cmd.indexOf("?id=") + 4));
                Path path = Path.of("db/wiseSaying/" + targetId + ".json");

                if (Files.exists(path)) {
                    String obj = Files.readString(path, StandardCharsets.UTF_8);
                    JSONObject readJson = new JSONObject(obj);

                    int id = readJson.getInt("id");
                    String content = readJson.getString("content");
                    String author = readJson.getString("author");
                    json.put("id", id);

                    System.out.println("명언(기존) : " + content);
                    System.out.print("명언 : ");
                    json.put("content", sc.nextLine());

                    System.out.println("작가(기존) : " + author);
                    System.out.print("작가 : ");
                    json.put("author", sc.nextLine());

                    Files.writeString(path, json.toString(4), StandardCharsets.UTF_8);

                } else {
                    System.out.println(targetId+"번 명언은 존재하지 않습니다.");
                }
            }
            else if(cmd.equals("빌드")){
                StringBuilder sb = new StringBuilder();
                sb.append("[\n"); // JSON 배열 시작

                Path folder = Path.of("db/wiseSaying");
                int count = 0;

                if (Files.exists(folder)) {
                    for (int i = 1; i <= LastId; i++) {
                        Path file = Path.of("db/wiseSaying/" + i + ".json");
                        if (Files.notExists(file)) continue; // 파일 없으면 건너뛰기

                        String content = Files.readString(file, StandardCharsets.UTF_8);

                        if (count > 0) sb.append(",\n"); // 두 번째 이후에는 쉼표 추가
                        sb.append(content);

                        count++;
                    }
                }

                sb.append("\n]");

                Path dataPath = Path.of("db/wiseSaying/data.json");
                Files.createDirectories(dataPath.getParent());
                Files.writeString(dataPath, sb.toString(), StandardCharsets.UTF_8);
                System.out.println("data.json 파일의 내용이 갱신되었습니다.");
            }
        }
        sc.close();
    }
}

