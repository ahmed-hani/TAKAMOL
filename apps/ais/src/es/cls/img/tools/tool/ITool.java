package es.cls.img.tools.tool;

import es.cls.img.tools.tool.transform.ITransform;

public interface ITool<T> {

    T process(Destination d) throws Exception;

    public void addTransformOnOpen(ITransform transform);

    public void addTransformOnSave(ITransform transform);
}
