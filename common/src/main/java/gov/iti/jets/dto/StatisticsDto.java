package gov.iti.jets.dto;

import gov.iti.jets.enums.Gender;

import java.io.Serializable;
import java.util.Map;

public class StatisticsDto implements Serializable {
    private long allUsersCount;
    private long allOnlineUserCount;
    private long allGroupCount;
    private Map<String, Long> countriesStats;
    private Map<Gender, Long> genderStats;

    public StatisticsDto() {

    }

    public StatisticsDto(long allUsersCount, Map<Gender, Long> genderStats, Map<String, Long> countriesStats, long allOnlineUserCount, long allGroupCount) {
        this.allUsersCount = allUsersCount;
        this.genderStats = genderStats;
        this.countriesStats = countriesStats;
        this.allOnlineUserCount = allOnlineUserCount;
        this.allGroupCount = allGroupCount;
    }

    public long getAllUsersCount() {
        return allUsersCount;
    }

    public void setAllUsersCount(long allUsersCount) {
        this.allUsersCount = allUsersCount;
    }

    public Map<Gender, Long> getGenderStats() {
        return genderStats;
    }

    public void setGenderStats(Map<Gender, Long> genderStats) {
        this.genderStats = genderStats;
    }

    public Map<String, Long> getCountriesStats() {
        return countriesStats;
    }

    public void setCountriesStats(Map<String, Long> countriesStats) {
        this.countriesStats = countriesStats;
    }

    public long getAllGroupCount() {
        return allGroupCount;
    }

    public void setAllGroupCount(long allGroupCount) {
        this.allGroupCount = allGroupCount;
    }

    public long getAllOnlineUserCount() {
        return allOnlineUserCount;
    }

    public void setAllOnlineUserCount(long allOnlineUserCount) {
        this.allOnlineUserCount = allOnlineUserCount;
    }
}
