package com.example.grade;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class GradeController {

    private final String[] SUBJECTS = {"국어", "수학", "영어", "과학", "사회"};

    @GetMapping("/")
    public String index(Model model) {
        // 초기 화면 로딩 시 필요한 데이터 설정
        initializeModel(model, new double[5], new double[5]);
        return "index";
    }

    @PostMapping("/calculate")
    public String calculate(
            @RequestParam(value = "scores", required = false) double[] scores,
            @RequestParam(value = "weights", required = false) double[] weights,
            Model model) {

        // null 체크 및 초기화
        if (scores == null) scores = new double[5];
        if (weights == null) weights = new double[5];

        List<String> errors = new ArrayList<>();
        double totalScore = 0;
        double weightedSum = 0;
        double totalWeight = 0;

        // 1. 유효성 검사 및 총점 계산
        for (int i = 0; i < 5; i++) {
            if (scores[i] > 100) {
                errors.add("⚠️ " + SUBJECTS[i] + " 점수가 100점을 초과했습니다.");
            }
            totalScore += scores[i];
            weightedSum += scores[i] * weights[i];
            totalWeight += weights[i];
        }

        // 2. 가중치 총합 검사
        if (totalWeight > 5.0) {
            errors.add("⚠️ 가중치 총합이 5.0을 초과했습니다. (현재: " + String.format("%.2f", totalWeight) + ")");
        }

        // 3. 결과 계산 및 모델에 저장
        if (errors.isEmpty()) {
            double average = (totalWeight == 0) ? 0 : weightedSum / totalWeight;
            model.addAttribute("totalScore", String.format("%.2f", totalScore));
            model.addAttribute("average", String.format("%.2f", average));
            model.addAttribute("totalWeightStr", String.format("%.2f", totalWeight) + " / 5.0");
        } else {
            model.addAttribute("errors", errors);
        }

        // 입력값 유지를 위해 다시 모델에 담음
        initializeModel(model, scores, weights);

        return "index";
    }

    // 모델 초기화 및 입력값 유지용 헬퍼 메소드
    private void initializeModel(Model model, double[] scores, double[] weights) {
        model.addAttribute("subjects", SUBJECTS);
        model.addAttribute("scores", scores);
        model.addAttribute("weights", weights);
    }
}