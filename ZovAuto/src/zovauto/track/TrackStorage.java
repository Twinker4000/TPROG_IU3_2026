package zovauto.track;

import zovauto.race.Track;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TrackStorage {

    private static final Path TRACKS_FILE = Path.of("tracks", "custom_tracks.dat");
    private static final int MIN_TRACKS = 3;
    private final List<Track> tracks;

    public TrackStorage() {
        this.tracks = new ArrayList<>(load());
    }

    public void addTrack(Track track) {
        tracks.add(track);
        save();
    }

    public void updateTrack(Track oldTrack, Track newTrack) {
        int idx = tracks.indexOf(oldTrack);
        if (idx >= 0) {
            tracks.set(idx, newTrack);
            save();
        }
    }

    public boolean deleteTrack(Track track) {
        if (tracks.size() <= MIN_TRACKS) return false;
        tracks.remove(track);
        save();
        return true;
    }

    public List<Track> getTracks() {
        return Collections.unmodifiableList(tracks);
    }

    public boolean isEmpty() {
        return tracks.isEmpty();
    }

    public int getMinTracks() { return MIN_TRACKS; }

    @SuppressWarnings("unchecked")
    private List<Track> load() {
        if (!Files.exists(TRACKS_FILE)) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(TRACKS_FILE.toFile()))) {
            return (List<Track>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Не удалось загрузить треки: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    private void save() {
        try {
            Files.createDirectories(TRACKS_FILE.getParent());
            try (ObjectOutputStream oos = new ObjectOutputStream(
                    new FileOutputStream(TRACKS_FILE.toFile()))) {
                oos.writeObject(new ArrayList<>(tracks));
            }
        } catch (IOException e) {
            System.err.println("Не удалось сохранить треки: " + e.getMessage());
        }
    }
}