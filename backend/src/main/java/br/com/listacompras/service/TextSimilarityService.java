package br.com.listacompras.service;

import org.springframework.stereotype.Service;

import java.text.Normalizer;

@Service
public class TextSimilarityService {
    public String normalize(String value) {
        if (value == null) {
            return "";
        }
        String noAccent = Normalizer.normalize(value.toLowerCase(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return noAccent.replaceAll("[^a-z0-9 ]", " ").trim().replaceAll("\\s+", " ");
    }

    public double similarity(String first, String second) {
        String a = normalize(first);
        String b = normalize(second);
        if (a.isBlank() && b.isBlank()) return 1.0;
        if (a.isBlank() || b.isBlank()) return 0.0;
        int distance = levenshtein(a, b);
        int max = Math.max(a.length(), b.length());
        return 1.0 - ((double) distance / max);
    }

    private int levenshtein(String a, String b) {
        int[] previous = new int[b.length() + 1];
        int[] current = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) previous[j] = j;
        for (int i = 1; i <= a.length(); i++) {
            current[0] = i;
            for (int j = 1; j <= b.length(); j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                current[j] = Math.min(Math.min(current[j - 1] + 1, previous[j] + 1), previous[j - 1] + cost);
            }
            int[] temp = previous;
            previous = current;
            current = temp;
        }
        return previous[b.length()];
    }
}
