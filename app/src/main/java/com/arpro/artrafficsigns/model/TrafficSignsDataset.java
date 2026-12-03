package com.arpro.artrafficsigns.model;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * 12 standard Indian RTO traffic signs with official Motor Vehicles Act rules & fines.
 */
public final class TrafficSignsDataset {

    private static final List<TrafficSign> ALL_SIGNS;

    static {
        List<TrafficSign> list = new ArrayList<>();

        list.add(new TrafficSign(
                "stop", "M-1", "Stop", SignCategory.MANDATORY,
                "Come to a complete halt before the stop line or intersection and proceed only when the way is completely clear.",
                "Always check cross-traffic and pedestrians from both directions before moving.",
                "Rs. 500 (1st offence), Rs. 1,500 repeat — Sec 119 / 177 MV Act"
        ));

        list.add(new TrafficSign(
                "no_entry", "M-2", "No Entry", SignCategory.MANDATORY,
                "Entry of all motor vehicles beyond this point is strictly prohibited, usually indicating a one-way road.",
                "Do not enter; follow an alternate permitted route.",
                "Rs. 500 to Rs. 5,000 fine — Sec 177 / 184 MV Act"
        ));

        list.add(new TrafficSign(
                "speed_limit_50", "M-3", "Speed Limit 50", SignCategory.MANDATORY,
                "Maximum permissible speed on this stretch of road is 50 km/h under normal traffic conditions.",
                "Maintain steady speed at or below 50 km/h and watch for urban crossings.",
                "Rs. 1,000 to Rs. 2,000 (LMV) — Sec 112 / 183 MV Act"
        ));

        list.add(new TrafficSign(
                "school_ahead", "C-1", "School Ahead", SignCategory.CAUTIONARY,
                "Warns drivers of a school zone ahead where children may suddenly cross the road.",
                "Slow down below 25 km/h, stay alert, and avoid unnecessary honking.",
                "Rs. 1,000 to Rs. 5,000 for reckless driving in school zone — Sec 184 MV Act"
        ));

        list.add(new TrafficSign(
                "sharp_right_turn", "C-2", "Sharp Right Turn", SignCategory.CAUTIONARY,
                "Alerts motorists of an upcoming sharp bend to the right with limited visibility.",
                "Brake before entering the curve, stay in your lane, and never overtake.",
                "Rs. 1,000 to Rs. 5,000 for dangerous curve overtaking — Sec 184 MV Act"
        ));

        list.add(new TrafficSign(
                "pedestrian_crossing", "C-3", "Pedestrian Crossing", SignCategory.CAUTIONARY,
                "Indicates a zebra crossing ahead where pedestrians have legal right-of-way.",
                "Slow down well before the stripes and stop if anyone is waiting or crossing.",
                "Rs. 500 to Rs. 2,000 for failing to yield — Sec 177 / 184 MV Act"
        ));

        list.add(new TrafficSign(
                "no_parking", "M-4", "No Parking", SignCategory.MANDATORY,
                "Parking vehicles along this kerb is prohibited to prevent traffic congestion.",
                "Use an authorized parking bay or designated lot nearby.",
                "Rs. 500 to Rs. 1,500 + towing charges — Sec 122 / 177A MV Act"
        ));

        list.add(new TrafficSign(
                "one_way", "M-5", "One Way", SignCategory.MANDATORY,
                "Traffic is legally permitted to travel only in the single direction shown by the arrow.",
                "Never reverse or drive against the one-way traffic flow.",
                "Rs. 500 to Rs. 5,000 fine — Sec 177 / 184 MV Act"
        ));

        list.add(new TrafficSign(
                "u_turn_prohibited", "M-6", "U-Turn Prohibited", SignCategory.MANDATORY,
                "Making a U-turn at this junction or median cut is strictly forbidden.",
                "Drive ahead to the next permitted U-turn bay or roundabout.",
                "Rs. 500 to Rs. 1,500 fine — Sec 119 / 177 MV Act"
        ));

        list.add(new TrafficSign(
                "hospital", "I-1", "Hospital", SignCategory.INFORMATORY,
                "Informs motorists of a hospital ahead and marks a mandatory silence zone.",
                "Do not blow the horn and always give clear passage to ambulances.",
                "Rs. 1,000 to Rs. 2,000 for honking in silence zone — Sec 194F MV Act"
        ));

        list.add(new TrafficSign(
                "men_at_work", "C-4", "Men at Work", SignCategory.CAUTIONARY,
                "Warns that road construction or maintenance workers are active ahead.",
                "Reduce speed significantly, obey flagmen, and watch for barricades.",
                "Rs. 1,000 to Rs. 5,000 for endangering road workers — Sec 184 MV Act"
        ));

        list.add(new TrafficSign(
                "horn_prohibited", "M-7", "Horn Prohibited", SignCategory.MANDATORY,
                "Using vehicle horns is strictly banned in this silence zone (schools, hospitals, courts).",
                "Drive patiently and use headlight flash at night instead of honking.",
                "Rs. 1,000 (1st offence), Rs. 2,000 repeat — Sec 194F MV Act"
        ));

        ALL_SIGNS = Collections.unmodifiableList(list);
    }

    private TrafficSignsDataset() {}

    public static List<TrafficSign> getAllSigns() {
        return ALL_SIGNS;
    }

    public static List<TrafficSign> filter(@Nullable SignCategory category, @Nullable String query) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<TrafficSign> result = new ArrayList<>();
        for (TrafficSign sign : ALL_SIGNS) {
            if (category != null && sign.getCategory() != category) {
                continue;
            }
            if (q.isEmpty()
                    || sign.getName().toLowerCase(Locale.ROOT).contains(q)
                    || sign.getCode().toLowerCase(Locale.ROOT).contains(q)
                    || sign.getRule().toLowerCase(Locale.ROOT).contains(q)) {
                result.add(sign);
            }
        }
        return result;
    }

    @Nullable
    public static TrafficSign findById(@Nullable String id) {
        if (id == null) return null;
        for (TrafficSign s : ALL_SIGNS) {
            if (s.getId().equals(id)) return s;
        }
        return null;
    }

    public static String getDailyTip() {
        String[] tips = {
                "Tip: Red Octagon means STOP — always halt completely before the white stop line.",
                "Tip: Never honk near Hospitals or Schools — silence zone violations attract Rs. 1,000+ fines.",
                "Tip: Always slow down before a Sharp Turn, not in the middle of the curve.",
                "Tip: Pedestrians always have first right-of-way on a Zebra Crossing."
        };
        int day = (int) ((System.currentTimeMillis() / (1000L * 60 * 60 * 24)) % tips.length);
        return tips[Math.abs(day)];
    }
}
