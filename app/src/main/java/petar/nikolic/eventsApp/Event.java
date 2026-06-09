package petar.nikolic.eventsApp;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


public class Event {

    private int id;
    private String name;
    private String description;
    private String location;
    private String dateTime;
    private String category;
    private int imageResId;
    private boolean isPromoted;
    private int capacity;
    private int attendingCount;
    private double averageRating;
    private int ratingCount;
    private boolean isExclusive;

    public Event(String name, String description, String location, String dateTime,
                               String category, int imageResId, boolean isPromoted, int capacity)
    {  // ovo je specijalni dogadjaj.
        this.name = name;
        this.description = description;
        this.location = location;
        this.dateTime = dateTime;
        this.category = category;
        this.imageResId = imageResId;
        this.isPromoted = isPromoted;
        this.capacity = capacity;
        this.attendingCount = 0;
        this.averageRating = 0.0;
        this.ratingCount = 0;
    }

    public Event(String name, String description, String location, String dateTime,
                    String category, int imageResId)
    { // ovo je regularan dogadjaj.
        this.name = name;
        this.description = description;
        this.location = location;
        this.dateTime = dateTime;
        this.category = category;
        this.imageResId = imageResId;
        this.attendingCount = 0;
        this.averageRating = 0.0;
        this.ratingCount = 0;
    }


    public Event(int id, String name, String description, String location, String dateTime,
                 String category, int imageResId, boolean isPromoted, int capacity,
                 int attendingCount, double averageRating, int ratingCount) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.location = location;
        this.dateTime = dateTime;
        this.category = category;
        this.imageResId = imageResId;
        this.isPromoted = isPromoted;
        this.capacity = capacity;
        this.attendingCount = attendingCount;
        this.averageRating = averageRating;
        this.ratingCount = ratingCount;
    }

    public boolean isPast(String dateTime)
    {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        LocalDateTime eventTime = LocalDateTime.parse(dateTime, formatter);

        return eventTime.isBefore(LocalDateTime.now());
    }

    public void addRating(int rating)
    {
        double suma = ratingCount * averageRating + (double)rating;
        averageRating = suma / (ratingCount + 1);
        ratingCount++;
    }

    public String getName() {return name;}
    public String getDescription(){return description;}
    public String getLocation(){return location;}
    public String getDateTime(){return dateTime;}
    public String getCategory(){return category;}
    public int getImageResId(){return imageResId;}
    public boolean getIsPromoted(){return isPromoted;}
    public int getCapacity(){return capacity;}
    public int getAttendingCount(){return attendingCount;}
    public double getAvgRating(){return averageRating;}
    public int getRatingCount(){return ratingCount;}
    public int getId() {return id;}
    public boolean isExclusive(){return isExclusive;}




    public void setName(String name) {this.name = name;}
    public void setDescription(String description){this.description=description;}
    public void setLocation(String location){this.location=location;}
    public void setDateTime(String dateTime){this.dateTime=dateTime;}
    public void setCategory(String category){this.category=category;}
    public void setImageResId(int imageResId){this.imageResId=imageResId;}
    public void setIsPromoted(boolean isPromoted){this.isPromoted=isPromoted;}
    public void setCapacity(int capacity){this.capacity=capacity;}
    public void setAttendingCount(int attendingCount){this.attendingCount=attendingCount;}
    public void setAvgRating(double averageRating){this.averageRating=averageRating;}
    public void setRatingCount(int ratingCount){this.ratingCount=ratingCount;}
    public void setId(int id) {this.id = id;}
    private void setExclusive(boolean isExclusive){this.isExclusive=isExclusive;}

}
