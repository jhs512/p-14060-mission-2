package com.back;

import java.io.*;
import java.util.*;


public class Main {

    static List<SayList> sayList = new ArrayList<>();
    static int lastId = 0;

    public static void main(String[] args) {
        System.out.println("== 명언 앱 ==");

        try {
            lastId = Function.loadData(sayList);
        } catch (IOException e) {
            System.out.println("데이터 불러오기 실패: " + e.getMessage());
        }

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.print("명령) ");
            String cmd = sc.nextLine().trim();

            if (cmd.equals("종료")) {
                System.out.println("명언 앱을 종료합니다.");
                break;

            } else if (cmd.equals("등록")) {
                System.out.print("명언 : ");
                String saying = sc.nextLine();

                System.out.print("작가 : ");
                String author = sc.nextLine();

                int id = ++lastId;
                SayList newSay = new SayList(id, saying, author);
                sayList.add(newSay);

                try {
                    Function.saveSayToFile(newSay);
                    Function.saveLastId(lastId);
                } catch (IOException e) {
                    System.out.println("저장 실패: " + e.getMessage());
                }

                System.out.println(id + "번 명언이 등록되었습니다.");

            } else if (cmd.equals("목록")) {
                System.out.println("번호 / 작가 / 명언");
                System.out.println("--------------------");
                for (int i = sayList.size() - 1; i >= 0; i--) {
                    SayList say = sayList.get(i);
                    System.out.println(say.id + " / " + say.author + " / " + say.saying);
                }

            } else if (cmd.startsWith("삭제?id=")) {
                int id = Integer.parseInt(cmd.substring("삭제?id=".length()));

                boolean found = false;
                for (int i = 0; i < sayList.size(); i++) {
                    SayList say = sayList.get(i);
                    if (say.id == id) {
                        sayList.remove(i);
                        Function.deleteFile(id);
                        System.out.println(id + "번 명언이 삭제되었습니다.");
                        found = true;
                        break;
                    }
                }

                if (!found) {
                    System.out.println(id + "번 명언은 존재하지 않습니다.");
                }

            } else if (cmd.startsWith("수정?id=")) {
                int id = Integer.parseInt(cmd.substring("수정?id=".length()));

                SayList target = findById(id);

                if (target == null) {
                    System.out.println(id + "번 명언은 존재하지 않습니다.");
                    continue;
                }

                System.out.println("명언(기존) : " + target.saying);
                System.out.print("명언 : ");
                target.saying = sc.nextLine();

                System.out.println("작가(기존) : " + target.author);
                System.out.print("작가 : ");
                target.author = sc.nextLine();

                try {
                    Function.saveSayToFile(target);
                } catch (IOException e) {
                    System.out.println("수정 저장 오류: " + e.getMessage());
                }

                System.out.println(id + "번 명언이 수정되었습니다.");
            }

            else if (cmd.equals("빌드")) {
                try {
                    Function.buildDataJson(sayList);
                    System.out.println("data.json 파일의 내용이 갱신되었습니다.");
                } catch (IOException e) {
                    System.out.println("빌드 중 오류 발생 : " + e.getMessage());
                }
            }
        }
        sc.close();
    }

    public static SayList findById(int id) {
        for (SayList s : sayList) {
            if (s.id == id) return s;
        }
        return null;
    }

}

