package gestor;
import java.io.Serializable;
public class Project implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int id; private String name; private String description;
    public Project(int id, String name, String description) { this.id=id; this.name=name; this.description=description; }
    public int getId(){ return id; } public String getName(){ return name; } public String getDescription(){ return description; }
    @Override public String toString(){ return id + " - " + name; }
}
