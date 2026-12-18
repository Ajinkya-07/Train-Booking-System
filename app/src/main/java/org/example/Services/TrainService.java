package org.example.Services;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.Collectors;

import org.example.Entities.Train;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

public class TrainService {
	
	private Train train;
	
	private List<Train> trainList;
	
	private ObjectMapper objectMapper = new ObjectMapper();
	
	private static final String USERS_PATH = "src/main/java/org/example/localDb/trains.json";
	
	
	public TrainService(Train train) throws IOException{
		this.train = train;
		loadTrains();
	}
	
	public TrainService() throws IOException{
		loadTrains();
	}
	
	public List<Train> loadTrains() throws IOException{
		File trains = new File(USERS_PATH);
		this.trainList = objectMapper.readValue(trains, new TypeReference<List<Train>>() {});
		return this.trainList;
	}
	
	public List<Train> searchTrains(String sou, String des){
		return trainList.stream().filter(t -> validTrain(t,sou,des)).collect(Collectors.toList());
	}
	
	private boolean validTrain(Train train,String source, String destination) {
		List<String> stationOrder = train.getStations().stream().map(String::toLowerCase).collect(Collectors.toList());
		
		int sourceIndex = stationOrder.indexOf(source.toLowerCase());
		int destinationIndex = stationOrder.indexOf(destination.toLowerCase());
		
		return sourceIndex != -1 && destinationIndex != -1 && sourceIndex<destinationIndex;
	}
	
	
	public void addOrUpdateTrain(Train updatedTrain) throws IOException{
		OptionalInt index = java.util.stream.IntStream.range(0, trainList.size()).filter(i -> trainList.get(i).getTrainId().equalsIgnoreCase(updatedTrain.getTrainId()))
	            .findFirst();
		
		if (index.isPresent()) {
	        trainList.set(index.getAsInt(), updatedTrain);
	    } else {
	        trainList.add(updatedTrain);
	    }
	    saveTrainListToFile();
	}
	
	private void saveTrainListToFile() throws IOException {
	    File trainFile = new File(USERS_PATH);
	    objectMapper.writeValue(trainFile, trainList);
	}
}
