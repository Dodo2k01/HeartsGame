package app.DataCollection;

public abstract class RecordML {

    protected abstract String getFileName();

    protected abstract String getCSVHeader();

    protected abstract String toCSV();

    protected String getHeaderFor(String prefix, int size) {
        StringBuilder sb = new StringBuilder();
        for(int i=0; i<size; i++) sb.append(prefix).append("_").append(i).append(",");
        return sb.toString();
    }
}
