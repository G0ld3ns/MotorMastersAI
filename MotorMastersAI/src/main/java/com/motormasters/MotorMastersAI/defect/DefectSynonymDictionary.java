package com.motormasters.MotorMastersAI.defect;

import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class DefectSynonymDictionary {

    // Rules-based synonym dictionary — maps canonical defect type to recognized phrases
    private static final Map<String, List<String>> DICTIONARY = new LinkedHashMap<>();

    static {
        DICTIONARY.put("rust", Arrays.asList(
                "rūdys", "rūdžių", "rūdijęs", "rūdija", "surūdijęs", "surūdijusi",
                "korozija", "korozijos", "koroduojantis", "koroduoja",
                "rust", "rusty", "corrosion", "corroded", "oxidation", "oxidized"
        ));

        DICTIONARY.put("dent", Arrays.asList(
                "įlenkimas", "įlenkta", "įlenktas", "įspaudas", "įmušimas",
                "smūgio žymė", "deformuota", "deformuotas", "suglamžyta", "suglamžytas",
                "dent", "dented", "ding", "crease", "buckled", "deformed"
        ));

        DICTIONARY.put("scratch", Arrays.asList(
                "įbrėžimas", "įbrėžimai", "įbrėžta", "braižyta", "subraižyta", "subraižytas",
                "įdrėskimas", "drėkstelėjimas", "paviršiaus pažeidimas",
                "scratch", "scratched", "scraped", "scuff", "scuffed", "abrasion"
        ));

        DICTIONARY.put("crack", Arrays.asList(
                "įtrūkimas", "įtrūkęs", "įtrūkusi", "įtrūksta", "plyšys", "plyšys", "plyšęs",
                "lūžis", "lūžęs", "sutrūkinėjęs",
                "crack", "cracked", "cracking", "fracture", "split", "chipped"
        ));

        DICTIONARY.put("paint_damage", Arrays.asList(
                "dažų pažeidimas", "nudažyta", "dažai lupasi", "dažų plikimas",
                "dažų žymės", "pakraštyje pažeista", "perdrožimas", "dažai nuplukę",
                "paint damage", "paint chipping", "paint peeling", "repainted", "overspray", "paint fade"
        ));

        DICTIONARY.put("windshield_damage", Arrays.asList(
                "priekinio stiklo įtrūkimas", "stiklas įtrūkęs", "stiklo plyšys",
                "akmenukų žymės stikle", "stiklas sutrūkinėjęs",
                "windshield crack", "cracked windshield", "stone chip", "chipped glass", "broken windshield"
        ));

        DICTIONARY.put("tire_wear", Arrays.asList(
                "padangos susidėvėjusios", "padangos plikos", "padangos nusidėvėjusios",
                "reikia keisti padangas", "padangų protektoriaus gylis mažas",
                "tire wear", "worn tires", "bald tires", "tires need replacement", "low tread"
        ));

        DICTIONARY.put("engine_issue", Arrays.asList(
                "variklis blogai dirba", "variklis barška", "variklio triukšmas",
                "dūmai iš variklio", "variklis rūksta", "variklio gedimas",
                "engine knock", "engine noise", "smoking engine", "engine fault", "engine problem", "misfiring"
        ));

        DICTIONARY.put("transmission_issue", Arrays.asList(
                "pavarų dėžė neveikia", "pavarų dėžės gedimas", "sunku įjungti pavaras",
                "pavarų dėžė barkšt", "automatinė dėžė slysta",
                "transmission problem", "gearbox fault", "slipping gears", "transmission failure", "gear grind"
        ));

        DICTIONARY.put("interior_damage", Arrays.asList(
                "salonas pažeistas", "sėdynės suplyšusios", "kilimėliai susidėvėję",
                "prietaisų skydelis įtrūkęs", "salonas blogas",
                "interior damage", "torn seats", "worn interior", "dashboard crack", "cabin damage"
        ));
    }

    /**
     * Returns the full dictionary (canonical type → phrases).
     */
    public Map<String, List<String>> getDictionary() {
        return Collections.unmodifiableMap(DICTIONARY);
    }

    /**
     * Finds all matching defect types for a given text (case-insensitive).
     * Returns a map of: canonicalType → matched phrase
     */
    public Map<String, String> findMatches(String text) {
        String lower = text.toLowerCase();
        Map<String, String> matches = new LinkedHashMap<>();

        for (Map.Entry<String, List<String>> entry : DICTIONARY.entrySet()) {
            for (String phrase : entry.getValue()) {
                if (lower.contains(phrase.toLowerCase())) {
                    matches.putIfAbsent(entry.getKey(), phrase);
                    break;
                }
            }
        }

        return matches;
    }
}