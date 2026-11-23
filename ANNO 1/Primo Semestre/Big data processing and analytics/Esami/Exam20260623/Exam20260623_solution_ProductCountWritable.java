package it.polito.bigdata.hadoop;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

import org.apache.hadoop.io.Writable;

/* This class is used to store a product identifier and a number of purchases */
public class ProductCountWritable implements Comparable<ProductCountWritable>, Writable {

    private String pid; // product identifier
    private Integer count; // number of purchases

    public ProductCountWritable(String pid, Integer count) {
        this.pid = pid;
        this.count = count;
    }

    public ProductCountWritable(ProductCountWritable other) {
        this.pid = new String(other.getPid());
        this.count = Integer.valueOf(other.getCount());
    }

    public ProductCountWritable() {
    }

    public String getPid() {
        return pid;
    }

    public void setPid(String pid) {
        this.pid = pid;
    }

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }

    @Override
    public int compareTo(ProductCountWritable other) {

        if (this.count.compareTo(other.getCount()) != 0) {
            return this.count.compareTo(other.getCount());
        } else {
            /*
             * If the count values are equal, the first PID according to the
             * lexicographical order is the best one.
             */
            return other.getPid().compareTo(this.pid);
        }
    }

    @Override
    public void readFields(DataInput in) throws IOException {
        pid = in.readUTF();
        count = in.readInt();
    }

    @Override
    public void write(DataOutput out) throws IOException {
        out.writeUTF(pid);
        out.writeInt(count);
    }

    public String toString() {
        return new String(pid + "," + count);
    }
}
