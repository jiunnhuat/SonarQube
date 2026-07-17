package com.sddevops.sonarqube_maven.eclipse;

import java.util.*;
import java.io.*;
import java.net.*;
import org.json.JSONObject;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SongCollection {

    private ArrayList<Song> songs = new ArrayList<>();
    private int capacity;
    private LocalDateTime timeCreated;

    public SongCollection() {
    	/*songs.add(new Song("0001","good 4 u","Olivia Rodrigo",3.59));
    	songs.add(new Song("0002","Peaches","Justin Bieber",3.18));
    	songs.add(new Song("0003","MONTERO","Lil Nas X",2.3));
    	songs.add(new Song("0004","bad guy","Billie Eilish",3.14));*/

        this.capacity = 20;
        this.timeCreated = LocalDateTime.now();
    }

    public SongCollection(int capacity) {
        this.capacity = capacity;
        this.timeCreated = LocalDateTime.now();
    }

    public List<Song> getSongs() {
        return songs;
    }

    public String getYearCreated() {
        return String.valueOf(this.timeCreated.getYear());
    }
    
    public String getFullDateCreated() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return this.timeCreated.format(formatter);
    }
    
    public String compareCollection(SongCollection other) {
        if (this.timeCreated.isBefore(other.timeCreated)) {
            return "My collection is older!";
        } else if (this.timeCreated.isEqual(other.timeCreated)) {
            return "My collection was created at the same time!";
        } else {
            return "My collection is newer!";
        }
    }
    
    public void addSong(Song song) {
    	if(songs.size() != capacity) {
    		songs.add(song);
    	}
    }
    
    public ArrayList<Song> sortSongsByTitle() {         
        Collections.sort(songs, Song.titleComparator);         
        return songs;     
    } 
    
    public ArrayList<Song> sortSongsBySongLength() {         
        Collections.sort(songs, Song.songLengthComparator);         
        return songs;     
    } 
    
    public Song findSongsById(String id) {
    	for (Song s : songs) { 		      
            if(s.getId().equals(id)) return s;
       }
    	return null;
    }

    public Song findSongByTitle(String title) {
    	for (Song s : songs) { 		      
            if(s.getTitle().equals(title)) return s;
       }
    	return null;
    }
    
    // Cleaned up method layout
    protected String fetchSongJson() {
        String urlString = "https://mocki.io/v1/e1b14dea-d272-4b03-b102-252325168182";
        try {
            // FIX: Using the overridable helper method link here
            HttpURLConnection conn = openConnection(urlString);
            conn.setRequestMethod("GET");

            if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                in.close();
                return response.toString();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // New isolation wrapper that Mockito can safely hook into
    protected HttpURLConnection openConnection(String urlString) throws Exception {
        URL url = new URL(urlString);
        return (HttpURLConnection) url.openConnection();
    }
    
    public Song fetchSongOfTheDay() {
        try {
            String jsonStr = fetchSongJson();
            if (jsonStr == null) return null;

            JSONObject json = new JSONObject(jsonStr);

            Song song = new Song(
                json.getString("id"),
                json.getString("title"),
                json.getString("artiste"),
                json.getDouble("songLength")
            );
            
            if (song.getArtiste().equals("Taylor Swift")) {
                song.setArtiste("TS");
                this.addSong(song);
            } else if (song.getArtiste().equals("Bruno Mars")) {
                song.setArtiste("BM");
                this.addSong(song);
            }

            return song;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}