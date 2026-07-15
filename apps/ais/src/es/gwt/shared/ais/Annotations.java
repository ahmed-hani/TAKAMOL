package es.gwt.shared.ais;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class Annotations extends ArrayList<Annotation> implements Serializable {
    private Annotation currentAnnotation;

    public static class Comparators {
        public static Comparator<Annotation> POSITION = new Comparator<Annotation>() {
            @Override
            public int compare(Annotation o1, Annotation o2) {
                int c = o1.getClientY() - o2.getClientY();
                if (Math.abs(c) < 100) {
                    c = o1.getClientX() - o2.getClientX();
                }
                return c;
            }

        };
        
        
        public static Comparator<Annotation> DATE = new Comparator<Annotation>() {
            @Override
            public int compare(Annotation o1, Annotation o2) {
                return  o1.getCreateDate().compareTo(o2.getCreateDate()); 
            }

        };
    }
    
    
    
    
    
    
    public Annotations() {
        super();
    }
    
    
    
    public Annotation getCurrentAnnotation() {
        return currentAnnotation;
    }



    public void setCurrentAnnotation(Annotation currentAnnotation) {
        if (currentAnnotation == null) {
            this.currentAnnotation = null;
        }
        else {
            int idx = getAnnotIndex(currentAnnotation);
            this.currentAnnotation = get(idx);
        }
    }

    
    

    public Annotation getNextAnnotation(boolean rollover) {
        Annotation next = null;
        
        int idx = -1;
        if (currentAnnotation != null) {
            idx = getAnnotIndex(currentAnnotation);
        }
        
        
        if(idx<this.size()-1) {
            idx++;
        }
        else if (rollover){
            idx = 0;
        }
        
        if (idx>=0) {
            next = this.get(idx);
            currentAnnotation = next;
        }
        return next;
    }

    public Annotation getPrevAnnotation(boolean rollover) {
        Annotation prev = null;
        
        int idx = size();
        if (currentAnnotation != null) {
            idx = getAnnotIndex(currentAnnotation);
        }
      
        
        if(idx>0) {
            idx--;
        }
        else if (rollover){
            idx = this.size()-1;
        }
        
        if (idx>=0) {
            prev = this.get(idx);
            currentAnnotation = prev;
        }
        return prev;
    }
    
    
    
   



    public void putAnnotation(Annotation annot) {
        int index = getAnnotIndex(annot);
        if (index>-1) {
            this.set(index, annot);
        }
        else {
            this.set(index, annot);
        }
    }
    
    public boolean replaceAnnotation(Annotation annot) {
        boolean find = false;
        int index = getAnnotIndex(annot);
        if (index>-1) {
            this.set(index, annot);
            find = true;
        }
        return find;
    }

    private int getAnnotIndex(Annotation annot) {
        int index = -1;
        
        for (int i=0; i<this.size(); i++) {
            Annotation a = this.get(i);
            if (a.getId().equals(annot.id)) {
                index =i;
                break;
            }
        }
        return index;
    }

    public void removeAnnotation(Annotation annot) {
        int index = getAnnotIndex(annot);
        if (index>-1) {
            this.remove(index);
        }        
    }

    
    public Annotation get(String id) {
        Annotation annot = null;
        for (Annotation a : this) {
            if (a.getId().equals(id)) {
                annot = a;
                break;
            }
        }
        return annot;
    }



    public void sort2(Comparator<Annotation> comparator) {
        Collections.sort(this, comparator);
    }
    
    
    
    
    
}
