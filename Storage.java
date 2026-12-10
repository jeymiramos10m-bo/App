package gestor;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Storage {
    private static final Path FILE = Paths.get("gestor-datos.dat");
    public static class Data implements Serializable {
        private static final long serialVersionUID=1L;
        public List<Task> tasks=new ArrayList<>();
        public List<Project> projects=new ArrayList<>();
        public int nextTaskId=1, nextProjectId=1;
    }
    public static Data load(){
        if(!Files.exists(FILE)) return new Data();
        try(ObjectInputStream in=new ObjectInputStream(Files.newInputStream(FILE))){return (Data)in.readObject();}
        catch(Exception ex){return new Data();}
    }
    public static void save(Data data){
        try(ObjectOutputStream out=new ObjectOutputStream(Files.newOutputStream(FILE))){out.writeObject(data);}
        catch(IOException ex){throw new RuntimeException("No se pudieron guardar los datos: "+ex.getMessage(),ex);}
    }
}
