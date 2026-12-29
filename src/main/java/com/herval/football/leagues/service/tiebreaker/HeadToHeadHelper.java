package com.herval.football.leagues.service.tiebreaker;

import com.herval.football.leagues.domain.entity.Match;
import com.herval.football.leagues.domain.entity.Standing;

import java.util.List;
import java.util.UUID;

public final class HeadToHeadHelper {

    private HeadToHeadHelper() {}

    public static int compareHeadToHead(Standing a, Standing b, List<Match> matches) {
        UUID idA = a.getClub().getId();
        UUID idB = b.getClub().getId();

        int ptsA = 0, ptsB = 0;
        int gdA = 0, gdB = 0;
        int gfA = 0, gfB = 0;

        for (Match m : matches) {
            UUID home = m.getHomeClub().getId();
            UUID away = m.getAwayClub().getId();

            if ((home.equals(idA) && away.equals(idB)) || (home.equals(idB) && away.equals(idA))) {
                int hScore = m.getAwayScore();
                int aScore = m.getAwayScore();

                if (home.equals(idA)) {
                    gfA += hScore; gfB += aScore;
                    gdA += (hScore - aScore); gdB += (aScore - hScore);

                    if (hScore > aScore) ptsA += 3;
                    else if (hScore < aScore) ptsB += 3;
                    else {
                        ptsA++;
                        ptsB++;
                    };
                } else {
                    gfB += hScore; gfA += aScore;
                    gdB += (hScore - aScore); gdA += (aScore - hScore);

                    if (hScore > aScore) ptsB += 3;
                    else if (hScore < aScore) ptsA += 3;
                    else {
                        ptsA++;
                        ptsB++;
                    };
                }
            }
        }

        if (ptsA != ptsB) return Integer.compare(ptsB, ptsA);
        if (gdA != gdB) return Integer.compare(gdB, gdA);
        return Integer.compare(gfB, gfA);
    }
}
