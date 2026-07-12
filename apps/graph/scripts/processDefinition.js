Jpdl = Class.create();

//##process-definition
Jpdl.ProcessDefinition = Class.create();
Jpdl.ProcessDefinition.TAGNAME = "process-definition";

Jpdl.ProcessDefinition.prototype = {
    initialize: function(name) { 
        //name    attribute   optional    the name of the process
        this['name']=name;
        //swimlane    element [0..*]  the swimlanes used in this process. The swimlanes represent process roles and they are used for task assignments.
        this['swimlane']=[];
        //start-state element [0..1]  the start state of the process. Note that a process without a start-state is valid, but cannot be executed.
        this['start-state']=null;
        //{end-state|state|node|task-node|process-state|super-state|fork|join|decision}   element [0..*]  the nodes of the process definition. Note that a process without nodes is valid, but cannot be executed.
        this['nodes'] = [];
        //event   element [0..*]  the process events that serve as a container for actions
        this['event']=[]
        //{action|script|create-timer|cancel-timer}   element [0..*]  global defined actions that can be referenced from events and transitions. Note that these actions must specify a name in order to be referenced.
        this['ascc'] = [];        //task    element [0..*]  global defined tasks that can be used in e.g. actions.
        this['task']= [];
        //exception-handler   element [0..*]  a list of exception handlers that applies to all exceptions thrown by delegation classes thrown in this process definition.
        this['exception-handler']=[];
    },
    
    
    getStartState: function() {
        return this['start-state'];    
    },
    
    setStartState: function(startState) {
        this['start-state']=startState;    
    },
    
    
    getNodes: function() {
        return this['nodes'];    
    },
    
    addNode: function(node) {
        this['nodes'].push(node);
    },  
    
    
    
    toXML: function(level) {
        var xml = '<?xml version="1.0" encoding="UTF-8"?>\n'
        var dn = new Jpdl.DefinitionNode(Jpdl.ProcessDefinition.TAGNAME, level);
        dn.addAttribute(this, "name");
        dn.addElement(this, "swimlane");
        dn.addElement(this, "start-state");
        dn.addElement(this, "nodes");
        dn.addElement(this, "event");
        dn.addElement(this, "ascc");
        dn.addElement(this, "task");
        dn.addElement(this, "exception-handler");
        
        return xml + dn.xml();    
    } 
}
Jpdl.ProcessDefinition.parseXML=function(node) {
    var name = node.getAttribute("name");
    var processDefinition = new Jpdl.ProcessDefinition(name);
    
    processDefinition['swimlane']=Jpdl.Utils.instanciateArray(node, "swimlane", Jpdl.Swimlane);
    processDefinition['start-state']=Jpdl.Utils.instanciateObject(node, "start-state", Jpdl.StartState);
    processDefinition['nodes'] = Jpdl.Utils.instanciateArray(node, "end-state|state|node|task-node|process-state|super-state|fork|join|decision");
    processDefinition['event']=Jpdl.Utils.instanciateArray(node, "event", Jpdl.Event);
    processDefinition['ascc'] = Jpdl.Utils.instanciateArray(node, "action|script|create-timer|cancel-timer");
    processDefinition['task']= Jpdl.Utils.instanciateArray(node, "task", Jpdl.Task);
    processDefinition['exception-handler']=Jpdl.Utils.instanciateArray(node, "exception-handler", Jpdl.ExceptionHandler);
    processDefinition['ascc'] = Jpdl.Utils.instanciateArray(node, "action|script|create-timer|cancel-timer");
    
    return processDefinition;
}


//##CommonNode
Jpdl.CommonNode = Class.create();

Jpdl.CommonNode.prototype = {
    initialize: function(name) {
        //name    attribute   required    the name of the node
        this['name'] = name;
        //async   attribute   { true | false }, false is the default  If set to true, this node will be executed asynchronously. See also Section 4.3.4, �Asynchronous continuations�
        this['async'] = "";
        //transition  element [0..*]  the leaving transitions. Each transition leaving a node *must* have a distinct name. A maximum of one of the leaving transitions is allowed to have no name. The first transition that is specifed is called the default transition. The default transition is taken when the node is left without specifying a transition.
        this['transition'] = [];
        //event   element [0..*]  supported event types: {node-enter|node-leave}
        this['event'] = [];
        //exception-handler   element [0..*]  a list of exception handlers that applies to all exceptions thrown by delegation classes thrown in this process node.
        this['exception-handler'] = [];
        //timer   element [0..*]  specifies a timer that monitors the duration of an execution in this node.
        this['timer'] = [];
        //description
        this['description'] = "";
        
        //ES properties
        this['bounds'] = null;
        this['active'] = "";
        
        
    },
    
    getDescription: function() {
        if( this["description"] == null) {
            this["description"] = "";
        }
        return (this["description"]);  
    },
    
    setDescription: function(desc) {
        this["description"] = desc;  
    },
    
    //TODO : gerer plusieurs event de meme type 
    getEvent: function(type) {
        var event = null;
        
        for (var i=0; i<this['event'].length; i++) {
            var tmpEvent = this['event'][i];
            if (tmpEvent.type == type) {
               event = tmpEvent;
               break; 
            }
        }
        
        if (event  == null) {
            event =  new Jpdl.Event(type);
            this['event'].push(event);
        }
        return event;
    },
    
    addTransition: function(transition) {
        this['transition'].push(transition);
    },
    
    getTransitions: function() {
        return this['transition'];
    },
    
    clearTransitions: function() {
        this['transition'] = [];
    },
    
    setBounds: function(b) {
        this['bounds'] = new Jpdl.Bounds(b.x, b.y, b.w, b.h);
    },
    
    getBounds: function() {
        return this['bounds'];
    },
    
    getDN: function(tagname, level) {
        var dn = new Jpdl.DefinitionNode(tagname, level);
        dn.addAttribute(this, "name");
        dn.addAttribute(this, "async");
        dn.addElement(this,  "description");
        dn.addElement(this, "transition");
        dn.addElement(this, "event");
        dn.addElement(this, "exception-handler");
        dn.addElement(this, "timer");
        dn.addBounds(this['bounds']);
        
        
        
        return dn;    
    } 
}
Jpdl.CommonNode.parseXML=function(nodeObject, node) {
    nodeObject['name'] = node.getAttribute("name");
    nodeObject['async'] = node.getAttribute("async");;
    nodeObject['transition'] = Jpdl.Utils.instanciateArray(node, "transition", Jpdl.Transition);
    nodeObject['event'] = Jpdl.Utils.instanciateArray(node, "event", Jpdl.Event);
    nodeObject['exception-handler'] = Jpdl.Utils.instanciateArray(node, "exception-handler", Jpdl.ExceptionHandler);
    nodeObject['timer'] = Jpdl.Utils.instanciateArray(node, "timer", Jpdl.Timer);
    nodeObject['description'] = Jpdl.Utils.instanciateObject(node, "description", String);
    
    nodeObject['bounds'] = Jpdl.Bounds.instanciate(node);
    nodeObject['active'] = node.getAttribute("active");
}



//##node
Jpdl.Node = Class.create();
Jpdl.Node.TAGNAME = "node";
Object.extend(Jpdl.Node.prototype, Jpdl.CommonNode.prototype);

Jpdl.Node.prototype._cInitialize = Jpdl.CommonNode.prototype.initialize;

Object.extend(Jpdl.Node.prototype, {
    initialize: function(name) {
        this._cInitialize(name);
        //{action|script|create-timer|cancel-timer}   element 1   a custom action that represents the behaviour for this node
        this['ascc'] = null; 
    },
    
    setASCC: function(ascc) {
        this['ascc'] = ascc;
    },
    
    getClass: function(node) {
        return Jpdl.Node;
    },
   
    toXML: function(level) {
        var dn = this.getDN(Jpdl.Node.TAGNAME, level);
        dn.addElement(this, "ascc");
        
        return dn.xml();    
    }
})

Jpdl.Node.parseXML=function(node) {
    var nodeObject = new Jpdl.Node(); 
    Jpdl.CommonNode.parseXML(nodeObject, node);
    nodeObject['ascc'] = Jpdl.Utils.instanciateObject(node, "action|script|create-timer|cancel-timer");
    return nodeObject;
}








//##start-state
Jpdl.StartState = Class.create();
Jpdl.StartState.TAGNAME = "start-state";


Jpdl.StartState.prototype = {
    initialize: function(name) {
        //name    attribute   optional    the name of the node
        this['name'] = name
        //task    element [0..1]  the task to start a new instance for this process or to capture the process initiator. See Section 11.7, �Swimlane in start task�
        this['task'] = null;
        //event   element [0..*]  supported event types: {node-leave}
        this['event']=[];
        //transition  element [0..*]  the leaving transitions. Each transition leaving a node *must* have a distinct name.
        this['transition']=[];
        //exception-handler   element [0..*]  a list of exception handlers that applies to all exceptions thrown by delegation classes thrown in this process node.
        this['exception-handler'] = [];

        //description
        this['description'] = "";
        //ES bounds
        this['bounds'] = null;
        
    },
    
    getDescription: function() {
        if( this["description"] == null) {
            this["description"] = "";
        }
        return (this["description"]);  
    },
    
    setDescription: function(desc) {
        this["description"] = desc;  
    },
    
    
    addTransition: function(transition) {
        this['transition'].push(transition);
    },
    
    getTransitions: function() {
        return this['transition'];
    },
    
    clearTransitions: function() {
        this['transition'] = [];
    },
    
    //TODO : gerer plusieurs event de meme type 
    getEvent: function(type) {
        var event = null;
        
        for (var i=0; i<this['event'].length; i++) {
            var tmpEvent = this['event'][i];
            if (tmpEvent.type == type) {
               event = tmpEvent;
               break; 
            }
        }
        
        if (event  == null) {
            event =  new Jpdl.Event(type);
            this['event'].push(event);
        }
        return event;
    },
    
    setBounds: function(b) {
        this['bounds'] = new Jpdl.Bounds(b.x, b.y, b.w, b.h);
    },
    
    getTask: function() {
        var task = this['task'];
        if (!task) {
            this['task'] = new Jpdl.Task();
        }
        return this['task'];
    },
    
    getBounds: function() {
        return this['bounds'];
    },
    
    getClass: function(node) {
        return Jpdl.StartState;
    },
    
    toXML: function(level) {
        //init Task
        this.getTask();
        
        var dn = new Jpdl.DefinitionNode(Jpdl.StartState.TAGNAME, level);
        dn.addAttribute(this, "name");
        dn.addElement(this,  "description");
        dn.addElement(this, "task");
        dn.addElement(this, "event");
        dn.addElement(this, "transition");
        dn.addElement(this, "exception-handler");
        dn.addBounds(this['bounds']);  
        return dn.xml();    
    } 
}

Jpdl.StartState.parseXML=function(node) {
    var name = node.getAttribute("name");
    var startState = new Jpdl.StartState(name);
    startState['description'] = Jpdl.Utils.instanciateObject(node, "description", String);
    startState['task'] = Jpdl.Utils.instanciateObject(node, "task", Jpdl.Task);
    startState['event']=Jpdl.Utils.instanciateArray(node, "event", Jpdl.Event);
    startState['transition']=Jpdl.Utils.instanciateArray(node, "transition", Jpdl.Transition);
    startState['exception-handler'] = Jpdl.Utils.instanciateArray(node, "exception-handler", Jpdl.ExceptionHandler);
    startState['bounds']= Jpdl.Bounds.instanciate(node);
    return startState;
}

//##end-state
Jpdl.EndState = Class.create();
Jpdl.EndState.TAGNAME = "end-state";


Jpdl.EndState.prototype = {
    initialize: function(name) {
        //name    attribute   required    the name of the end-state
        this['name'] = name
        //event   element [0..*]  supported event types: {node-enter}
        this['event']=[];
        //exception-handler   element [0..*]  a list of exception handlers that applies to all exceptions thrown by delegation classes thrown in this process node.
        this['exception-handler'] = [];
        
        //description
        this['description'] = "";
        //ES bounds
        this['bounds'] = null;
        
    },
    
    getDescription: function() {
        if( this["description"] == null) {
            this["description"] = "";
        }
        return (this["description"]);  
    },
    
    setDescription: function(desc) {
        this["description"] = desc;  
    },
    
    getClass: function(node) {
        return Jpdl.EndState;
    },
    
    getTransitions: function() {
        return [];
    },
    
    clearTransitions: function() {
        this['transition'] = [];
    },
    
    //TODO : gerer plusieurs event de meme type 
    getEvent: function(type) {
        var event = null;
        
        for (var i=0; i<this['event'].length; i++) {
            var tmpEvent = this['event'][i];
            if (tmpEvent.type == type) {
               event = tmpEvent;
               break; 
            }
        }
        
        if (event  == null) {
            event =  new Jpdl.Event(type);
            this['event'].push(event);
        }
        return event;
    },
    
    setBounds: function(b) {
        this['bounds'] = new Jpdl.Bounds(b.x, b.y, b.w, b.h);
    },
    
    getBounds: function() {
        return this['bounds'];
    },
    
    toXML: function(level) {
        var dn = new Jpdl.DefinitionNode(Jpdl.EndState.TAGNAME, level);
        dn.addAttribute(this, "name");
        dn.addElement(this,  "description");
        dn.addElement(this, "event");
        dn.addElement(this, "exception-handler");
        dn.addBounds(this['bounds']);  
        return dn.xml();    
    } 
}

Jpdl.EndState.parseXML=function(node) {
    var name = node.getAttribute("name");
    var endState = new Jpdl.EndState(name);
    endState['description'] = Jpdl.Utils.instanciateObject(node, "description", String);
    endState['event']=Jpdl.Utils.instanciateArray(node, "event", Jpdl.Event);
    endState['exception-handler'] = Jpdl.Utils.instanciateArray(node, "exception-handler", Jpdl.ExceptionHandler);
    endState['bounds'] = Jpdl.Bounds.instanciate(node);   
    return endState;
}


//##state
Jpdl.State = Class.create();
Jpdl.State.TAGNAME = "state";
Object.extend(Jpdl.State.prototype, Jpdl.CommonNode.prototype);

Jpdl.State.prototype._cInitialize = Jpdl.CommonNode.prototype.initialize;

Object.extend(Jpdl.State.prototype, {
    initialize: function(name) {
        this._cInitialize(name);
    },
    
    getClass: function(node) {
        return Jpdl.State;
    },
    
    toXML: function(level) {
        var dn = this.getDN(Jpdl.State.TAGNAME, level);
        return dn.xml();    
    }
})

Jpdl.State.parseXML=function(node) {
    var state = new  Jpdl.State();
    Jpdl.CommonNode.parseXML(state, node);
    return state;
}
    

//##task-node
Jpdl.TaskNode = Class.create();
Jpdl.TaskNode.TAGNAME = "task-node";
Object.extend(Jpdl.TaskNode.prototype, Jpdl.CommonNode.prototype);

Jpdl.TaskNode.prototype._cInitialize = Jpdl.CommonNode.prototype.initialize;

Object.extend(Jpdl.TaskNode.prototype, {
    initialize: function(name) {
        this._cInitialize(name);
        //signal  attribute   optional    {unsynchronized|never|first|first-wait|last|last-wait}, default is last. signal specifies the effect of task completion on the process execution continuation.
        this['signal'] = "";
        //create-tasks    attribute   optional    {yes|no|true|false}, default is true. can be set to false when a runtime calculation has to determine which of the tasks have to be created. in that case, add an action on node-enter, create the tasks in the action and set create-tasks to false.
        this['create-tasks']=""; 
        //end-tasks   attribute   optional    {yes|no|true|false}, default is false. In case remove-tasks is set to true, on node-leave, all the tasks that are still open are ended.
        this['end-tasks']="";
        //task    element [0..*]  the tasks that should be created when execution arrives in this task node.
        this['task']=[];
         
    },
    
    getClass: function(node) {
        return Jpdl.TaskNode;
    },
    
    getTask: function() {
        var task = this['task'][0];
        if (!task) {
            task = new Jpdl.Task();
            this['task'].push(task);
        }
        return task;
    },
    
    
    getDescription: function() {
        var description = this.getTask().getDescription();
        if (!description) {
            description = Jpdl.CommonNode.prototype.getDescription.call(this)
        }
        return  description; 
    },
    
    setDescription: function(desc) {
        this.getTask().setDescription(desc);  
    },
    
    
    initTask: function() {
        var task = this.getTask();
        //init description
        var description = task.getDescription();
        if (!description) {
            this.setDescription(Jpdl.CommonNode.prototype.getDescription.call(this));
        }
    },
    
    toXML: function(level) {
        //init Task
        this.initTask();
        
        var dn = this.getDN(Jpdl.TaskNode.TAGNAME, level);
        dn.addAttribute(this, "signal");
        dn.addAttribute(this, "create-tasks");
        dn.addAttribute(this, "end-tasks");
        dn.addElement(this, "task");
        
        return dn.xml();    
    }
})

Jpdl.TaskNode.parseXML=function(node) {
    var tasknode = new Jpdl.TaskNode() 
    Jpdl.CommonNode.parseXML(tasknode, node);
    tasknode['signal'] = node.getAttribute("signal");
    tasknode['create-tasks'] = node.getAttribute("create-tasks");
    tasknode['end-tasks'] = node.getAttribute("creendate-tasks");
    tasknode['task'] = Jpdl.Utils.instanciateArray(node, "task", Jpdl.Task);
             
    return tasknode;
}



//##process-state
Jpdl.ProcessState = Class.create();
Jpdl.ProcessState.TAGNAME = "process-state";
Object.extend(Jpdl.ProcessState.prototype, Jpdl.CommonNode.prototype);

Jpdl.ProcessState.prototype._cInitialize = Jpdl.CommonNode.prototype.initialize;

Object.extend(Jpdl.ProcessState.prototype, {
    initialize: function(name) {
        this._cInitialize(name);
        //sub-process element 1   the sub process that is associated with this node
        this['sub-process']=null;
        //variable    element [0..*]  specifies how data should be copied from the super process to the sub process at the start and from the sub process to the super process upon completion of the sub process.
        this['variable']=[];
    },
    
    getSubProcess: function() {
        return this['sub-process'];
    },
    
    setSubProcess: function(subProc) {
        this['sub-process'] = subProc;
    },
    
    getClass: function(node) {
        return Jpdl.ProcessState;
    },
    
    toXML: function(level) {
        var dn = this.getDN(Jpdl.ProcessState.TAGNAME, level);
        dn.addElement(this, "sub-process");
        dn.addElement(this, "variable");
        
        return dn.xml();    
    }
})

Jpdl.ProcessState.parseXML=function(node) {
    var processState = new Jpdl.ProcessState() 
    Jpdl.CommonNode.parseXML(processState, node);
    
    processState['sub-process'] = Jpdl.Utils.instanciateObject(node, "sub-process", Jpdl.SubProcess);
    processState['variable'] = Jpdl.Utils.instanciateArray(node, "variable", Jpdl.Variable);
    return processState;
}

//##super-state
Jpdl.SuperState = Class.create();
Jpdl.SuperState.TAGNAME = "super-state";
Object.extend(Jpdl.SuperState.prototype, Jpdl.CommonNode.prototype);

Jpdl.SuperState.prototype._cInitialize = Jpdl.CommonNode.prototype.initialize;

Object.extend(Jpdl.SuperState.prototype, {
    initialize: function(name) {
    this._cInitialize(name);
    //{end-state|state|node|task-node|process-state|super-state|fork|join|decision}    element    [0..*]    the nodes of the superstate. superstates can be nested.
    this['nodes'] = [];
    },
    
    getClass: function(node) {
        return Jpdl.SuperState;
    },
    
    toXML: function(level) {
        var dn = this.getDN(Jpdl.SuperState.TAGNAME, level);
        dn.addElement(this, 'nodes');
        return dn.xml();    
    }
})

Jpdl.SuperState.parseXML=function(node) {
    var superState = new Jpdl.SuperState() 
    Jpdl.CommonNode.parseXML(superState, node);
    superState['nodes'] = Jpdl.Utils.instanciateArray(node, "end-state|state|node|task-node|process-state|super-state|fork|join|decision");
    
    return superState;
}



//##fork
Jpdl.Fork = Class.create();
Jpdl.Fork.TAGNAME = "fork";
Object.extend(Jpdl.Fork.prototype, Jpdl.CommonNode.prototype);

Jpdl.Fork.prototype._cInitialize = Jpdl.CommonNode.prototype.initialize;

Object.extend(Jpdl.Fork.prototype, {
    initialize: function(name) {
        this._cInitialize(name);
    },
    
    
    getClass: function(node) {
        return Jpdl.Fork;
    },
    
    toXML: function(level) {
        var dn = this.getDN(Jpdl.Fork.TAGNAME, level);
        return dn.xml();    
    }
})

Jpdl.Fork.parseXML=function(node) {
    var fork = new Jpdl.Fork() 
    Jpdl.CommonNode.parseXML(fork, node);
    
    return fork;
}

//##join
Jpdl.Join = Class.create();
Jpdl.Join.TAGNAME = "join";
Object.extend(Jpdl.Join.prototype, Jpdl.CommonNode.prototype);

Jpdl.Join.prototype._cInitialize = Jpdl.CommonNode.prototype.initialize;

Object.extend(Jpdl.Join.prototype, {
    initialize: function(name) {
        this._cInitialize(name);
    },
    
    getClass: function(node) {
        return Jpdl.Join;
    },
    
    toXML: function(level) {
        var dn = this.getDN(Jpdl.Join.TAGNAME, level);
        return dn.xml();    
    }
})

Jpdl.Join.parseXML=function(node) {
    var join = new Jpdl.Join() 
    Jpdl.CommonNode.parseXML(join, node);
    return join;
}

//##decision
Jpdl.Decision = Class.create();
Jpdl.Decision.TAGNAME = "decision";
Object.extend(Jpdl.Decision.prototype, Jpdl.CommonNode.prototype);

Jpdl.Decision.prototype._cInitialize = Jpdl.CommonNode.prototype.initialize;

Object.extend(Jpdl.Decision.prototype, {
    initialize: function(name) {
        this._cInitialize(name);
        //handler  element either a 'handler' element or conditions on the transitions should be specified the name of a org.jbpm.jpdl.Def.DecisionHandler implementation
        this['handler'] = null;
        //transition conditions   attribute or element text on the transitions leaving a decision     the leaving transitions. Each leaving transitions of a node can have a condition. The decision will use these conditions to look for the first transition for which the condition evaluates to true. The first transition represents the otherwise branch. So first, all transitions with a condition are evaluated. If one of those evaluate to true, that transition is taken. If no transition with a condition resolves to true, the default transition (=the first one) is taken. See the condition element
        
    },
    
    getClass: function(node) {
        return Jpdl.Decision;
    },
    
    toXML: function(level) {
        var dn = this.getDN(Jpdl.Decision.TAGNAME, level);
        dn.addElement(this, 'handler');
        
        return dn.xml();    
    }
})

Jpdl.Decision.parseXML=function(node) {
    var decision = new Jpdl.Decision() 
    Jpdl.CommonNode.parseXML(decision, node);
    decision['handler'] = Jpdl.Utils.instanciateObject(node, "handler", Jpdl.Handler);    
    return decision;
}







//##event
Jpdl.Event = Class.create();
Jpdl.Event.TYPE__NODE_ENTER = "node-enter";
Jpdl.Event.TYPE__NODE_LEAVE = "node-leave";


Jpdl.Event.prototype = {
    initialize: function(type) {
        //type    attribute   required    the event type that is expressed relative to the element on which the event is placed
        this['type'] = type;
        //{action|script|create-timer|cancel-timer}   element [0..*]  the list of actions that should be executed on this event
        this['ascc'] = [];
    },
    
    addASCC: function(ascc) {
        this['ascc'].push(ascc);
    },
    
    getASCC: function() {
        return this['ascc'];
    },
    //remove ascc with class name classname
    removeASCC: function(classname) {
        var actions =[];
        for (var i=0; i<this['ascc'].length; i++) {
            var ascc = this['ascc'][i];
            if (ascc['class']  != classname) { 
                    actions.push(ascc);
            }
        }
        this['ascc']=actions;
    },
    
    getActions: function(classname) {
        var actions =[];
        for (var i=0; i<this['ascc'].length; i++) {
            var ascc = this['ascc'][i];
            if (ascc['class']  == classname) { 
                    actions.push(ascc);
            }
        }
        return actions;
    },
    
    
    getAction: function(classname) {
        var action = null;
        for (var i=0; i<this['ascc'].length; i++) {
             
            var ascc = this['ascc'][i]; 
            if (ascc['class']  == classname) { 
                    action = ascc;
                    break;
            }
        }
        return action;
    },
    
    getOneASCC: function(index) {
        return this['ascc'][index];
    },
    
    setASCC: function(ascc) {
        this['ascc'] = ascc;
    },
   
    toXML: function(level) {
        var dn = new Jpdl.DefinitionNode("event", level);
        dn.addAttribute(this, "type");
        dn.addElement(this, "ascc");
        
        return dn.xml();    
    }
}

Jpdl.Event.parseXML=function(node) {
    var type = node.getAttribute("type");
    var event = new Jpdl.Event(type);
    event['ascc'] = Jpdl.Utils.instanciateArray(node, "action|script|create-timer|cancel-timer");
    return event;
}

//##transition
Jpdl.Transition = Class.create();

Jpdl.Transition.prototype = {
    initialize: function(name, to, startPos, endPos) {
      //name    attribute   optional    the name of the transition. Note that each transition leaving a node *must* have a distinct name.
      this['name'] = name;
      //to  attribute   required    the hierarchical name of the destination node. For more information about hierarchical names, see Section 9.6.3, �Hierarchical names�
      this['to'] = to;
      //coordinates
      this.setStartPos(startPos);
      this.setEndPos(endPos);
      //condition   attribute or element text   optional    a guard condition expression. These condition attributes (or child elements) can be used in decision nodes, or to calculate the available transitions on a token at runtime.
        this['condition'] = null;
      //{action|script|create-timer|cancel-timer}   element [0..*]  the actions to be executed upon taking this transition. Note that the actions of a transition do not need to be put in an event (because there is only one)
      this['ascc'] = [];
      //exception-handler   element [0..*]  a list of exception handlers that applies to all exceptions thrown by delegation classes thrown in this process node.
      this['exception-handler'] = [];

      //description
      this['description'] = "";
   },
   
   setName:function(name) {
        this['name'] = name;
   },
   
   setCondition: function(expression) {
        this['condition'] = new Jpdl.Condition(expression);
   },
   
   getCondition: function(expression) {
        var expression = "";
        var condition =this['condition'];
        if (condition) {
            expression = condition.content;
        }
        return expression;
   },
   
   setASCC: function(ascc) {
        this['ascc'] = ascc;
   },
   
   setTo:function(to) {
        this['to'] = to;
   },
   
   getTo: function() {
        return this['to'];
   },
   
   getStartPos: function() {
       var pos = null;
       if (this.x1 && this.y1 && this.side1) {
           pos = {x: this.x1, y: this.y1, side: this.side1}; 
       }
       return pos;
   },
   
   setStartPos: function(startPos) {
      if (startPos) {
        this['x1'] = startPos.x; 
        this['y1'] = startPos.y; 
        this['side1'] = startPos.side; 
      }
   },
   
   
   getEndPos: function() {
       var pos = null;
       if (this.x2 && this.y2 && this.side2) {
           pos = {x: this.x2, y: this.y2, side: this.side2}; 
       }
       return pos;
   },
   
   setEndPos: function(endPos) {
      if (endPos) {
        this['x2'] = endPos.x;
        this['y2'] = endPos.y;
        this['side2'] = endPos.side;
      }
   },
   
   getDescription: function() {
       if( this["description"] == null) {
            this["description"] = "";
        }
       return (this["description"]);  
   },
    
   setDescription: function(desc) {
       this["description"] = desc;  
   },
    
   toXML: function(level) {
        var dn = new Jpdl.DefinitionNode("transition", level);
                
        dn.addAttribute(this, "name");
        dn.addAttribute(this, "to");
        dn.addAttribute(this, "x1");
        dn.addAttribute(this, "y1");
        dn.addAttribute(this, "side1");
        dn.addAttribute(this, "x2");
        dn.addAttribute(this, "y2");
        dn.addAttribute(this, "side2");
        dn.addElement(this, "description");
        dn.addElement(this, "condition");
        dn.addElement(this, "ascc");
        dn.addElement(this, "exception-handler");
        
        return dn.xml();    
    }
}

Jpdl.Transition.parseXML=function(node) {
    var name = node.getAttribute("name");
    var to = node.getAttribute("to");
    var x1 = node.getAttribute("x1");
    var y1 = node.getAttribute("y1");
    var side1 = node.getAttribute("side1");
    var x2 = node.getAttribute("x2");
    var y2 = node.getAttribute("y2");
    var side2 = node.getAttribute("side2");
    var transition = new Jpdl.Transition(name, to, {x: x1, y: y1, side: side1}, {x: x2, y: y2, side: side2});
    transition['description'] = Jpdl.Utils.instanciateObject(node, "description", String);
    transition['condition'] = Jpdl.Utils.instanciateObject(node, "condition", Jpdl.Condition);
    transition['ascc'] = Jpdl.Utils.instanciateArray(node, "action|script|create-timer|cancel-timer");
    transition['exception-handler'] = Jpdl.Utils.instanciateArray(node, "exception-handler", Jpdl.ExceptionHandler);
    
    return transition;
}

//##action
Jpdl.Action = Class.create();

Jpdl.Action.prototype = {
    initialize: function(name) {
        //name    attribute   optional    the name of the action. When actions are given names, they can be looked up from the process definition. This can be useful for runtime actions and declaring actions only once.
        this['name']=name;
        //class   attibute    either, a ref-name or an expression the fully qualified class name of the class that implements the org.jbpm.graph.def.ActionHandler interface.
        this['class']="";
        //ref-name    attibute    either this or class    the name of the referenced action. The content of this action is not processed further if a referenced action is specified.
        this['ref-name']="";
        //expression  attibute    either this, a class or a ref-name  A jPDL expression that resolves to a method. See also Section 18.3, ?Expressions?
        this['expression']="";
        //accept-propagated-events    attribute   optional    {yes|no|true|false}. Default is yes|true. If set to false, the action will only be executed on events that were fired on this action's element. for more information, see Section 9.5.4, ?Jpdl.Event propagation?
        this['accept-propagated-events']="";
        //config-type attribute   optional    {field|bean|constructor|configuration-property}. Specifies how the action-object should be constructed and how the content of this element should be used as configuration information for that action-object.
        this['config-type']="";
        //async   attibute    {true|false}    Default is false, which means that the action is executed in the thread of the execution. If set to true, a message will be sent to the command executor and that component will execute the action asynchonously in a separate transaction.
        this['async']="";
        //{content}   optional    the content of the action can be used as configuration information for your custom action implementations. This allows the creation of reusable delegation classes. For more about delegation configuration, see Section 18.2.3, ?Configuration of delegations?.
        //this['content']=""
        this['parameters'] = [];
        
        
    },
    
    setClassName : function(className) {
        this['class']= className;
    },
    
    getClassName : function() {
        return this['class'];
    },
    
   
        
    setRefName : function(refName) {
        this['ref-name']=refName;
    },
    
    getRefName : function(refName) {
        return this['ref-name'];
    },
    
    setExpression : function(expression) { 
        this['expression']=expression;
    },
    
    setAPE : function(ape){
        this['accept-propagated-events']=ape;
    },
    
    setConfigType : function (configType) {
        this['config-type']=configType;
    },
    setAsync : function(async) {
        this['async']=async;
    },
    
    /*setContent : function(content) {
        this['content']=content;
    },*/
    
    setParameters : function(parameters) {
        this['parameters'] = parameters;
    },
    
    
    getParameters : function() {
        return this['parameters'];
    },
    
    getParameter : function(parameterName) {
        var parameter = null;
        var parameters = this['parameters'];
        for (var i=0; i<parameters.length; i++) {
            if (parameterName == parameters[i].name) {
                parameter = parameters[i];
                break;
            }
        }
        return parameter;        
    },
    
    addParameter: function(parameter) {
        this.parameters.push(parameter);
    },
    
    setParameter: function(parameter) {
        var foundParameter = this.getParameter(parameter.name);
        if (!foundParameter) {
            this.addParameter(parameter);
        }
        else  {
            foundParameter.copy(parameter);
        }
    },
    
   toXML: function(level) {
        var dn = new Jpdl.DefinitionNode("action", level);
                
        dn.addAttribute(this, "name");
        dn.addAttribute(this, "class");
        dn.addAttribute(this, "ref-name");
        dn.addAttribute(this, "expression");
        dn.addAttribute(this, "accept-propagated-events");
        dn.addAttribute(this, "config-type");
        dn.addAttribute(this, "async");
        //dn.setContent(this.content);
        dn.addElement(this, "parameters");       
        return dn.xml();    
    }
}

Jpdl.Action.parseXML=function(node) {
    var name = node.getAttribute("name");
    var action = new Jpdl.Action(name);
    action['class']=node.getAttribute("class");
    action['ref-name']=node.getAttribute("ref-name");
    action['expression']=node.getAttribute("expression");
    action['accept-propagated-events']=node.getAttribute("accept-propagated-events");
    action['config-type']=node.getAttribute("config-type");
    action['async']=node.getAttribute("async");
    //action['content']=Jpdl.Utils.getContent(node);
    action['parameters'] = Jpdl.Utils.instanciateArray(node, "*", Jpdl.Parameter);
        
    return action;
}
    

//##parameter

Jpdl.Parameter = Class.create();

Jpdl.Parameter.prototype = {

   initialize: function(name, value) {
        this.name = name;
        this.value = value;
   },
   
   getName: function() {
        return this.name;
   },
   
   getValue: function() {
        return this.value;
   },
   
   isSimple: function() {
        return !(this.value instanceof Array);
   },
   
   copy: function(parameter) {
        this.initialize(parameter.name, parameter.value);
   },
   
   
   toXML: function(level) {
        var dn = new Jpdl.DefinitionNode(this.name, level);
        if (this.isSimple()) {
            dn.setContent(this.value);
        }
        else {
            dn.addElement(this, "value", "element");
        }
        return dn.xml();
   }
}
 
Jpdl.Parameter.parseXML=function(node) {
    var name = node.tagName;    
    var value = Jpdl.Utils.instanciateArray(node, "element", String);
    if (value.length==0) {
        value = Jpdl.Utils.getNodeValue(node);
    }
    var parameter = new Jpdl.Parameter(name, value);
    return parameter;
}


//##script
Jpdl.Script = Class.create();

Jpdl.Script.prototype = {
    initialize: function(name) {
        //name    attribute   optional    the name of the script-action. When actions are given names, they can be looked up from the process definition. This can be useful for runtime actions and declaring actions only once.
        this['name'] = name;
        //accept-propagated-events    attribute   optional [0..*] {yes|no|true|false}. Default is yes|true. If set to false, the action will only be executed on events that were fired on this action's element. for more information, see Section 9.5.4, ?Jpdl.Event propagation?
        this['accept-propagated-events'] ="";
        //expression  element [0..1]  the beanshell script. If you don't specify variable elements, you can write the expression as the content of the script element (omitting the expression element tag).
        this.expression=null;
        //variable    element [0..*]  in variable for the script. If no in variables are specified, all the variables of the current token will be loaded into the script evaluation. Use the in variables if you want to limit the number of variables loaded into the script evaluation.
        this.variables=[]
    },
    
    toXML: function(level) {
        var dn = new Jpdl.DefinitionNode("script", level);
        dn.addAttribute(this, "name");
        dn.addAttribute(this, "accept-propagated-events");
        dn.addElement (this, "expression");
        dn.addElement (this, "variables");
        
        return dn.xml();    
    },
        
    setExpression: function(expression) {
       this.expression = expression;                                                               
    },
    
    setAcceptPropagatedEvents: function(toggle) {
       this['accept-propagated-events'] = toggle;
    },
    
    addVariable: function(variable) {
            this.variables.push(variable);             
    }

}

Jpdl.Script.parseXML=function(node) {
    var name = node.getAttribute("name");
    var script = new Jpdl.Script(name);
    script['accept-propagated-events']=node.getAttribute("accept-propagated-events");
    script['expression']=  Jpdl.Utils.instanciateObject(node, "expression", Jpdl.Expression);
    script.variables = Jpdl.Utils.instanciateArray(node, "variable", Jpdl.Variable);
    return script;
}


        
//##expression
Jpdl.Expression = Class.create();

Jpdl.Expression.prototype = {
    initialize: function(content) {
        //{content}       a bean shell script.
        this.content = content;
    },
    
    toXML: function(level) {
        var dn = new Jpdl.DefinitionNode("expression", level);
        dn.setContent (this.content);
        return dn.xml();    
    }
}

Jpdl.Expression.parseXML=function(node) {
    return new Jpdl.Expression(Jpdl.Utils.getNodeValue(node));
}

//##variable
Jpdl.Variable = Class.create();

Jpdl.Variable.prototype = {
    initialize: function(name, access, mappedName) {
        //name    attribute   required    the process variable name
        this.name = name
        //access  attribute   optional    default is read,write. It is a comma separated list of access specifiers. The only access specifiers used so far are read, write and required.
        this.access= access;
        //mapped-name attribute   optional    this defaults to the variable name. it specifies a name to which the variable name is mapped. the meaning of the mapped-name is dependent on the context in which this element is used. for a script, this will be the script-variable-name. for a task controller, this will be the label of the task form parameter and for a process-state, this will be the variable name used in the sub-process.
        this.mappedName = mappedName;
    },
    
    toXML: function(level) {
        var dn = new Jpdl.DefinitionNode("variable", level);
        dn.addAttribute(this, "name");
        dn.addAttribute(this, "access");
        dn.addAttribute(this, "mappedName","mapped-name");
                
        return dn.xml();    
    }
}


Jpdl.Variable.parseXML=function(node) {
    var name = node.getAttribute("name");
    var variable = new Jpdl.Variable(name);
    variable['access']=node.getAttribute("access");
    variable['mappedName']=node.getAttribute("mapped-name");   
    return variable;
}



//##handler
Jpdl.Handler = Class.create();

Jpdl.Handler.prototype = {
    initialize: function() {
        //expression  attibute    either this or a class  A jPDL expression. The returned result is transformed to a string with the toString() method. The resulting string should match one of the leaving transitions. See also Section 18.3, ?Expressions?.
        this['expression'] = null;
        //class   attibute    either this or ref-name the fully qualified class name of the class that implements the org.jbpm.graph.node.DecisionHandler interface.
        this['class'] = "";
        //config-type attribute   optional    {field|bean|constructor|configuration-property}. Specifies how the action-object should be constructed and how the content of this element should be used as configuration information for that action-object.
        this['config-type']="";
        //{content}   optional    the content of the handler can be used as configuration information for your custom handler implementations. This allows the creation of reusable delegation classes. For more about delegation configuration, see Section 18.2.3, ?Configuration of delegations?.
        //this['content'] = "";
        this['parameters'] = [];
        
   },
   
   toXML: function(level) {
        var dn = new Jpdl.DefinitionNode("handler", level);
        dn.addAttribute(this, "expression");
        dn.addAttribute(this, "class");
        dn.addAttribute(this, "config-type");
        //dn.setContent(this['content']);
        dn.addElement(this, "parameters");      
        return dn.xml();    
    }
}

Jpdl.Handler.parseXML=function(node) {
    var handler = new Jpdl.Handler();
    handler['expression']=node.getAttribute("expression");
    handler['class']=node.getAttribute("class");
    handler['config-type']=node.getAttribute("config-type");
    //handler['content']=Jpdl.Utils.getContent(node);
    handler['parameters'] = Jpdl.Utils.instanciateArray(node, "*", Jpdl.Parameter);
    return handler;
}

//##timer
Jpdl.Timer = Class.create();

Jpdl.Timer.prototype = {
    initialize: function(name) {
        
        //name    attribute   optional    the name of the timer. If no name is specified, the name of the enclosing node is taken. Note that every timer should have a unique name.
        this['name'] = name;
        //duedate attribute   required    the duration (optionally expressed in business hours) that specifies the time period between the creation of the timer and the execution of the timer. See Section 15.1, �Duration� for the syntax.
        this['duedate'] = "";
        //repeat  attribute   optional    {duration | 'yes' | 'true'}after a timer has been executed on the duedate, 'repeat' optionally specifies duration between repeating timer executions until the node is left. If yes or true is specified, the same duration as for the due date is taken for the repeat. See Section 15.1, �Duration� for the syntax.
        this['repeat'] = "";
        //transition  attribute   optional    a transition-name to be taken when the timer executes, after firing the timer event and executing the action (if any).
        this['transition'] = "";
        //cancel-event    attribute   optional    this attribute is only to be used in timers of tasks. it specifies the event on which the timer should be cancelled. by default, this is the task-end event, but it can be set to e.g. task-assign or task-start. The cancel-event types can be combined by specifying them in a comma separated list in the attribute.
        this['cancel-event'] = "";
        //{action|script|create-timer|cancel-timer}   element [0..1]  an action that should be executed when this timer fires
        this['ascc'] = null;
    },
    
    setASCC: function(ascc) {
        this['ascc'] = ascc;
    },
    
    
    toXML: function(level) {
        var dn = new Jpdl.DefinitionNode("timer", level);
        dn.addAttribute(this, "name");
        dn.addAttribute(this, "duedate");
        dn.addAttribute(this, "repeat");
        dn.addAttribute(this, "transition");   
        dn.addAttribute(this, "cancel-event");
        dn.addElement(this, "ascc");      
        return dn.xml();    
    }
}

Jpdl.Timer.parseXML=function(node) {
    var timer = new Jpdl.Timer();
    timer['name']=node.getAttribute("name");
    timer['duedate']=node.getAttribute("duedate");
    timer['repeat']=node.getAttribute("repeat");
    timer['transition']=node.getAttribute("transition");
    timer['cancel-event']=node.getAttribute("cancel-event");
    timer['ascc']=Jpdl.Utils.instanciateObject(node, "action|script|create-timer|cancel-timer");
    
    return timer;
}


//##create-timer
Jpdl.Createtimer = Class.create();

Jpdl.Createtimer.prototype = {
    initialize: function(name) {
        //name    attribute   optional    the name of the timer. The name can be used for cancelling the timer with a cancel-timer action.
        this['name'] = name;
        //duedate attribute   required    the duration (optionally expressed in business hours) that specifies the the time period between the creation of the timer and the execution of the timer. See Section 15.1, �Duration� for the syntax.
        this['duedate'] = "";
        //repeat  attribute   optional    {duration | 'yes' | 'true'}after a timer has been executed on the duedate, 'repeat' optionally specifies duration between repeating timer executions until the node is left. If yes of true is specified, the same duration as for the due date is taken for the repeat. See Section 15.1, �Duration� for the syntax.
        this['repeat'] = "";
        //transition  attribute   optional    a transition-name to be taken when the timer executes, after firing the the timer event and executing the action (if any).
        this['transition'] = "";
    },
    
    toXML: function(level) {
        var dn = new Jpdl.DefinitionNode("create-timer", level);
        dn.addAttribute(this, "name");
        dn.addAttribute(this, "duedate");
        dn.addAttribute(this, "repeat");
        dn.addAttribute(this, "transition");   
        return dn.xml();    
    }
}
Jpdl.Createtimer.parseXML=function(node) {
    var timer = new Jpdl.Createtimer();
    timer['name']=node.getAttribute("name");
    timer['duedate']=node.getAttribute("duedate");
    timer['repeat']=node.getAttribute("repeat");
    timer['transition']=node.getAttribute("transition");
    return timer;
}

//##cancel-timer
Jpdl.CancelTimer = Class.create();

Jpdl.CancelTimer.prototype = {
    initialize: function(name) {
        //name    attribute   optional    the name of the timer to be cancelled.
        this['name'] = name;
    },
    
       
    toXML: function(level) {
        var dn = new Jpdl.DefinitionNode("cancel-timer", level);
        dn.addAttribute(this, "name");
        return dn.xml();    
    }
}
Jpdl.CancelTimer.parseXML=function(node) {
    var timer = new Jpdl.CancelTimer();
    timer['name']=node.getAttribute("name");
    return timer;
}



//##task
Jpdl.Task = Class.create();

Jpdl.Task.prototype = {
    initialize: function(name) {
        //name    attribute   optional    the name of the task. Named tasks can be referenced and looked up via the TaskMgmtDefinition
        this['name'] = name;
        //description
        this['description'] = "";
        //blocking    attribute   optional    {yes|no|true|false}, default is false. If blocking is set to true, the node cannot be left when the task is not finished. If set to false (default) a signal on the token is allowed to continue execution and leave the node. The default is set to false, because blocking is normally forced by the user interface.
        this['blocking'] = "";
        //signalling  attribute   optional    {yes|no|true|false}, default is true. If signalling is set to false, this task will never have the capability of trigering the continuation of the token.
        this['signalling'] = "";
        //duedate attribute   optional    is a duration expressed in absolute or business hours as explained in Chapter 15, Business calendar
        this['duedate'] = "";
        //swimlane    attribute   optional    reference to a swimlane. If a swimlane is specified on a task, the assignment is ignored.
        this['swimlane'] = null;
        //priority    attribute   optional    one of {highest, high, normal, low, lowest}. alternatively, any integer number can be specified for the priority. FYI: (highest=1, lowest=5)
        this['priority'] = "";
        //assignment  element optional    describes a delegation that will assign the task to an actor when the task is created.
        this['assignment'] = null;
        //event   element [0..*]  supported event types: {task-create|task-start|task-assign|task-end}. Especially for the task-assign we have added a non-persisted property previousActorId to the TaskInstance
        this['event'] = [];
        //exception-handler   element [0..*]  a list of exception handlers that applies to all exceptions thrown by delegation classes thrown in this process node.
        this['exception-handler'] = [];
        //timer   element [0..*]  specifies a timer that monitors the duration of an execution in this task. special for task timers, the cancel-event can be specified. by default the cancel-event is task-end, but it can be customized to e.g. task-assign or task-start.
        this['timer'] = [];
        //controller  element [0..1]  specifies how the process variables are transformed into task form parameters. the task form paramaters are used by the user interface to render a task form to the user.
        this['controller'] = null;
    },
    
    
    
    getDescription: function() {
        if( this["description"] == null) {
            this["description"] = "";
        }
        return (this["description"]);  
    },
    
    setDescription: function(desc) {
        this["description"] = desc;  
    },
    
    setBlocking: function(toggle) {
       this['blocking'] = toggle; 
    },
    setSignalling: function(toggle) {
        this['signalling'] = toggle;
    },
    
    setDuedate: function(duedateValue, duedateUnit, business) {
        if (duedateValue) {
            this['duedate'] = duedateValue + business?" business ":"" + ($F("dueDate-unit"));
        }
        else {
            this['duedate'] = "";
        }
    },
    
    
    setSwimlane: function(swimlane) {
        this['swimlane'] = swimlane;
    },
    setPriority: function(priority) {
        this['priority'] = priority;
    },
    setAssignment: function(assignment) {
        this['assignment'] = assignment;
    },
    
    getAssignment: function() {
        var assignment = this['assignment'];
        if (!assignment) {
            this['assignment'] = new Jpdl.Assignment("es.cls.flow.workflow.bpm.ESAssignmentHandler");
        }
        return this['assignment'];
    },
    
    addEvent: function(event) {
        this['event'].push(event);
    },
    
    
    getEvent: function(type) {
        var event = null;
        
        for (var i=0; i<this['event'].length; i++) {
            var tmpEvent = this['event'][i];
            if (tmpEvent.type == type) {
               event = tmpEvent;
               break; 
            }
        }
        return event;
    },
    
    
    removeEvent: function(event) {
        
        for (var i=0; i<this['event'].length; i++) {
            if (this['event'][i] == event) {
                this['event'][i] = null;
                this['event']  = this['event'].compact();
                break;
            }
        }
        
    },
    
    addExceptionHandler: function(exceptionhandler) {
        this['exception-handler'].push(exceptionhandler);
    },
    addTimer: function(timer) {
        this['timer'].push(timer);
    },
    setController: function(controller) {
        this['controller'] = controller;
    },
    
    getController: function(create) {
        var controller = this['controller'];
        if (!controller && create) {
            this['controller'] = new Jpdl.Controller();
        }
        return this['controller'];
    },
    
    
    toXML: function(level) {
        this.getAssignment();
    
        var dn = new Jpdl.DefinitionNode("task", level);
        dn.addAttribute(this, "name");
        
        dn.addAttribute(this, "blocking");
        dn.addAttribute(this, "signalling");
        dn.addAttribute(this, "duedate");
        dn.addAttribute(this, "description");
        dn.addElement(this, "assignment");
        dn.addElement(this, "event");
        dn.addElement(this, "exception-handler");
        dn.addElement(this, "timer");
        dn.addElement(this, "controller");
        return dn.xml();    
    }
}
Jpdl.Task.parseXML=function(node) {
    var task = new Jpdl.Task();
    task['name']=node.getAttribute("name");
    
    task['blocking']=node.getAttribute("blocking");
    task['signalling']=node.getAttribute("signalling");
    task['duedate']=node.getAttribute("duedate");
    task['description'] = node.getAttribute("description");
    
    task['assignment']=Jpdl.Utils.instanciateObject(node, "assignment", Jpdl.Assignment);
    task['event']=Jpdl.Utils.instanciateArray(node, "event", Jpdl.Event);
    task['exception-handler']=Jpdl.Utils.instanciateArray(node, "exception-handler", Jpdl.ExceptionHandler);
    task['timer']=Jpdl.Utils.instanciateArray(node, "timer", Jpdl.Timer);
    task['controller']=Jpdl.Utils.instanciateObject(node, "controller", Jpdl.Controller);
    
    return task;
}


//##swimlane
Jpdl.Swimlane= Class.create();

Jpdl.Swimlane.prototype = {
    initialize: function(name) {
        //name    attribute   required    the name of the swimlane. Swimlanes can be referenced and looked up via the TaskMgmtDefinition
        this['name'] = name;
        //assignment  element [1..1]  specifies a the assignment of this swimlane. the assignment will be performed when the first task instance is created in this swimlane.
        this['assignment'] = null;
    },
    
    setAssignment: function(assignment) {
        this['assignment'] = assignment;
    },
    
    toXML: function(level) {
        var dn = new Jpdl.DefinitionNode("swimlane", level);
        dn.addElement(this, "assignment");
        return dn.xml();    
    }
}
Jpdl.Swimlane.parseXML=function(node) {
    var swimlane = new Jpdl.Swimlane();
    swimlane['name']=node.getAttribute("name");
    swimlane['assignment']=Jpdl.Utils.instanciateObject(node, "assignment", Jpdl.Assignment);
    return swimlane;
}





//##assignment
Jpdl.Assignment = Class.create();

Jpdl.Assignment.prototype = {
    initialize: function(className, actorId, pooledActors, configType) {
        
        //expression  attribute   optional    For historical reasons, this attribute expression does not refer to the jPDL expression, but instead, it is an assignment expression for the jBPM identity component. For more information on how to write jBPM identity component expressions, see Section 11.11.2, �Jpdl.Assignment expressions�. Note that this implementation has a dependency on the jbpm identity component.
        this['expression'] = "";
        //actor-id    attribute   optional    An actorId. Can be used in conjunction with pooled-actors. The actor-id is resolved as an expression. So you can refer to a fixed actorId like this actor-id="bobthebuilder". Or you can refer to a property or method that returns a String like this: actor-id="myVar.actorId", which will invoke the getActorId method on the task instance variable "myVar".
        this['actor-id'] = actorId;
        //pooled-actors   attribute   optional    A comma separated list of actorIds. Can be used in conjunction with actor-id. A fixed set of pooled actors can be specified like this: pooled-actors="chicagobulls, pointersisters". The pooled-actors will be resolved as an expression. So you can also refer to a property or method that has to return, a String[], a Collection or a comma separated list of pooled actors.
        this['pooledActors'] = pooledActors; 
        //class   attribute   optional    the fully qualified classname of an implementation of org.jbpm.taskmgmt.def.AssignmentHandler
        this['class'] = className;
        //config-type attribute   optional    {field|bean|constructor|configuration-property}. Specifies how the assignment-handler-object should be constructed and how the content of this element should be used as configuration information for that assignment-handler-object.
        this['config-type'] = configType;
        //{content}   optional    the content of the assignment-element can be used as configuration information for your AssignmentHandler implementations. This allows the creation of reusable delegation classes. for more about delegation configuration, see Section 18.2.3, �Configuration of delegations�.
        //this['content'] = "";
        this['parameters'] = [];
    },
    
    setContent: function(content) {
        this['content'] = content;
    },
    
    setParameters : function(parameters) {
        this['parameters'] = parameters;
    },
    
    getParameters : function() {
        return this['parameters'];
    },
    
    getParameterValue : function(parameterName) {
        var parameterValue="";
        for (var i=0; i<this['parameters'].length; i++) {
            var parameter = this['parameters'][i];
            if (parameter.getName() ==  parameterName) {
                parameterValue = parameter.getValue();
                break;
            }
        }
        return parameterValue;
    },
    
    addParameter: function(parameter) {
        this.parameters.push(parameter);
    },
    
    
    toXML: function(level) {
        var dn = new Jpdl.DefinitionNode("assignment", level);
        dn.addAttribute(this, "expression");
        dn.addAttribute(this, "actor-id");
        dn.addAttribute(this, "pooledActors");
        dn.addAttribute(this, "class");
        dn.addAttribute(this, "config-type");
        //dn.setContent(this['content']);
        dn.addElement(this, "parameters");  
        return dn.xml();    
    }
}

Jpdl.Assignment.parseXML=function(node) {
    var assignment = new Jpdl.Assignment();
    assignment['expression']=node.getAttribute("expression");
    assignment['actor-id']=node.getAttribute("actor-id");
    assignment['pooledActors']=node.getAttribute("pooledActors");
    assignment['class']=node.getAttribute("class");
    assignment['config-type']=node.getAttribute("config-type");
    //assignment['content'] = Jpdl.Utils.getContent(node);
    assignment['parameters'] = Jpdl.Utils.instanciateArray(node, "*", Jpdl.Parameter);
    return assignment;
}

//##controller
Jpdl.Controller = Class.create();

Jpdl.Controller.prototype = {
    initialize: function() {
        //class   attribute   optional    the fully qualified classname of an implementation of org.jbpm.taskmgmt.def.TaskControllerHandler
        this['class'] = "";
        //config-type attribute   optional    {field|bean|constructor|configuration-property}. Specifies how the assignment-handler-object should be constructed and how the content of this element should be used as configuration information for that assignment-handler-object.
        this['config-type'] = "";
        //{content}       either the content of the controller is the configuration of the specified task controller handler (if the class attribute is specified. if no task controller handler is specified, the content must be a list of variable elements.
        this['content'] = "";
        //variable    element [0..*]  in case no task controller handler is specified by the class attribute, the content of the controller element must be a list of variables.
        this['variable'] = [];
     },
     
     setClass : function (className) {
        this['class'] = className;
     },
     
     setConfigType : function (configType) {
        this['config-type']=configType;
     },
     
     setContent : function(content) {
        this['content']=content;
     },

     addVariable: function(variable) {
            this.variable.push(variable);             
     },
     
     getVariables: function() {
            return this['variable'];    
     },
     
     removeAllVariables: function() {
            this['variable'] = [];    
     },
     
     
     toXML: function(level) {
        var dn = new Jpdl.DefinitionNode("controller", level);
        dn.addAttribute(this, "class");
        dn.addAttribute(this, "config-type");
        dn.addElement(this, "variable");
        //dn.setContent(this['content']);
        return dn.xml();    
    }
}

Jpdl.Controller.parseXML=function(node) {
    var controller = new Jpdl.Controller();
    controller['class']=node.getAttribute("class");
    controller['config-type']=node.getAttribute("config-type");
    
    controller['variable']=Jpdl.Utils.instanciateArray(node, "variable", Jpdl.Variable);
    controller['content'] = Jpdl.Utils.getContent(node);
    return controller;
}


//sub-process
Jpdl.SubProcess = Class.create();

Jpdl.SubProcess.prototype = {
    initialize: function(name, version) {
        //name    attribute   required    the name of the sub process. To know how you can test subprocesses, see Section 20.3, �Testing sub processes�
        this['name'] = name;
        //version attribute   optional    the version of the sub process. If no version is specified, the latest version of the given process will be taken.
        this['version'] = version;
    },
    
     toXML: function(level) {
        var dn = new Jpdl.DefinitionNode("sub-process", level);
        dn.addAttribute(this, "name");
        dn.addAttribute(this, "version");
        return dn.xml();    
    }
}
Jpdl.SubProcess.parseXML=function(node) {
    var subProcess = new Jpdl.SubProcess();
    subProcess['name']=node.getAttribute("name");
    subProcess['version']=node.getAttribute("version");
    
    //alert( subProcess['name']);
    return subProcess;
}

//condition
Jpdl.Condition = Class.create();

Jpdl.Condition.prototype = {
    initialize: function(content) {
        //{content} For backwards compatibility, the condition can also be entered with the 'expression' attribute, but that attribute is deprecated since 3.2    required    The contents of the condition element is a jPDL expression that should evaluate to a boolean. A decision takes the first transition (as ordered in the processdefinition.xml) for which the expression resolves to true. If none of the conditions resolve to true, the default leaving transition (== the first one) will be taken.
        this.content = content;
    },
        
    toXML: function(level) {
        var dn = new Jpdl.DefinitionNode("condition", level);
        dn.setContent (this.content);
        return dn.xml();    
    }
}

Jpdl.Condition.parseXML=function(node) {
    return new Jpdl.Condition(Jpdl.Utils.getNodeValue(node));
}


//exception-handler
Jpdl.ExceptionHandler = Class.create();

Jpdl.ExceptionHandler.prototype = {
    initialize: function() {
        //exception-class attribute   optional    specifies the fully qualified name of the java throwable class that should match this exception handler. If this attribute is not specified, it matches all exceptions (java.lang.Throwable).
        this['exception-class'] = "";
        //action  element [1..*]  a list of actions to be executed when an exception is being handled by this exception handler.
        this['action'] = [];
    },
    
    addAction : function (action) {
       this['action'].push(action); 
    },
    
    setExceptionClass : function (exceptionclass) {
       this['exception-class'] = exceptionclass;
    },

    toXML: function(level) {
        var dn = new Jpdl.DefinitionNode("exception-handler", level);
        dn.addAttribute(this, "exception-class");
        dn.addElement(this, "action");
        return dn.xml();    
    }
}

Jpdl.ExceptionHandler.parseXML=function(node) {
    var exceptionHandler = new Jpdl.ExceptionHandler();
    exceptionHandler['exception-class']=node.getAttribute("exception-class");
    exceptionHandler['action']=Jpdl.Utils.instanciateArray(node, "action", Jpdl.Action);
    
    return exceptionHandler;
}






//##############################################
//####   UTIL classes
//##############################################


Jpdl.Utils = Class.create();
Jpdl.Utils.CLASSREF = [];
Jpdl.Utils.CLASSREF["action"] = Jpdl.Action;
Jpdl.Utils.CLASSREF["script"] = Jpdl.Script;
Jpdl.Utils.CLASSREF["create-timer"] = Jpdl.Createtimer;
Jpdl.Utils.CLASSREF["cancel-timer"] = Jpdl.CancelTimer;

Jpdl.Utils.CLASSREF["end-state"] = Jpdl.EndState;
Jpdl.Utils.CLASSREF["state"] = Jpdl.State;
Jpdl.Utils.CLASSREF["node"] = Jpdl.Node;
Jpdl.Utils.CLASSREF["task-node"] = Jpdl.TaskNode;
Jpdl.Utils.CLASSREF["process-state"] = Jpdl.ProcessState;
Jpdl.Utils.CLASSREF["super-state"] = Jpdl.SuperState;
Jpdl.Utils.CLASSREF["fork"] = Jpdl.Fork;
Jpdl.Utils.CLASSREF["join"] = Jpdl.Join;
Jpdl.Utils.CLASSREF["decision"] = Jpdl.Decision;


Jpdl.Utils.getElementsByTagName= function(node, tagName) {
    var searchNodes = [];
    var children = node.childNodes;
    for (var i=0; i<children.length; i++) {
        var child = children[i];
        if (child.nodeType == 1 && child.tagName == tagName) {
            searchNodes.push(child);
        }
    }  
    return searchNodes;

}

Jpdl.Utils.instanciateObject = function(node, attName, classObject) {
    var object = null;
    
    var attnodes = Jpdl.Utils.getNodes(node, attName);
    if(attnodes.length>0) {
        var node = attnodes[0];
        object = Jpdl.Utils.getObject(node, classObject)
    }
    return object;
} 




Jpdl.Utils.clone= function(object) {
      var result = null;
      if (object != null) {
          result = new object.constructor()
          if (typeof(object) == 'string') {
                  result = object;
          }
          else {
          for (var property in object) {
            if (object[property]!= null) {
                if(object[property] instanceof Array){
                    result[property] = [];
                    for (var i = 0; i<object[property].length; i++) {
                        result[property].push(Jpdl.Utils.clone(object[property][i]));
                    }
                }
                else if (typeof(object[property]) == 'object') {
                  result[property] = Jpdl.Utils.clone(object[property]);
                }
                else {
                  result[property] = object[property]
                }
            }
          }
          }
      }
      return(result)
    }

Jpdl.Utils.instanciateArray = function(node, attName, classObject) {
        var objects = [];
        
        var attnodes=Jpdl.Utils.getNodes(node, attName);
        
        for (var i=0; i<attnodes.length; i++) {
            var node = attnodes[i];
            var object = Jpdl.Utils.getObject(node, classObject)
            objects.push(object);
        }
        return objects;
} 

Jpdl.Utils.getContent = function(node) {

    var xml = [];
    var children = node.childNodes;
    for (var i=0; i<children.length; i++) {
        if (children[i].nodeType == 1) {
            if(window.XMLSerializer) {            
                xml.push((new XMLSerializer()).serializeToString(children[i]));
            }
            else {
                xml.push(children[i].xml);
            }
        }
    }
    /*return (new XMLSerializer()).serializeToString(node);
    var firstchild = node.firstChild;
    if (firstchild) {
        content =  firstchild.nodeValue;
    }*/
    return xml.join("\n");
}


Jpdl.Utils.getNodes = function(node, attName) {
    var attnodes =[];
    if (attName == "*") {
        var nodes = node.childNodes; 
        for (var i=0; i<nodes.length; i++) {
            var node = nodes[i];
            if (node.nodeType == 1) {
                attnodes.push(node);
            }
        }
    }  
    else {
        var attsName = attName.split("|");
        for (var i=0; i<attsName.length; i++) {
            var nodes = Jpdl.Utils.getElementsByTagName(node, attsName[i]); 
            for (var j=0; j<nodes.length; j++) {
                attnodes.push(nodes[j]);
            }
        }
    }
    return attnodes;
}

Jpdl.Utils.getClassObject = function(node) {
    var tagname = node.tagName;
    var classObj = Jpdl.Utils.CLASSREF[tagname];
    return classObj;
}

Jpdl.Utils.getObject = function(node, classObject) {
    var tmpClassObject = classObject;
    if (!tmpClassObject) {
        tmpClassObject = Jpdl.Utils.getClassObject(node);
    }
    if (tmpClassObject == String) {
        var object = Jpdl.Utils.getNodeValue(node);
    }
    else {
        var object = tmpClassObject.parseXML(node);
    }
    
    return object;
}


Jpdl.Utils.getNodeValue = function(node) {
    var nodeValue = "";
    if (node.firstChild) {
        nodeValue = node.firstChild.nodeValue;
    }
    return nodeValue;
}


Jpdl.Utils.escapeXML = function(str) {
    str = str.replace(/&/g, "&amp;");
    str = str.replace(/>/g, "&gt;");   
    str = str.replace(/</g, "&lt;");  
    str = str.replace(/"/g, "&quot;");   
    str = str.replace(/'/g, "&#039;");   
    return str; 
} 




Jpdl.DefinitionNode = Class.create();

Jpdl.DefinitionNode.getIdent = function(level) {
    var ident = "";
    for (var i=0; i<3*level; i++) {
        ident += " ";
    }
    return ident;
};   

Jpdl.DefinitionNode.getXML=function(obj, eltName, level) {
    var xml;
   
    if (obj) {
        ++level; 
        if (obj.toXML) {
            xml = obj.toXML(level);
        }
        else {
            xml =  Jpdl.DefinitionNode.getIdent(level) + "<" + eltName+ ">" +  Jpdl.Utils.escapeXML(obj.toString()) + "</" + eltName+ ">";
        }
    }
    return xml;
};

Jpdl.DefinitionNode.prototype = {
    initialize: function(tagname, level) {
            this.tagname = tagname;
            this.attributes =[]
            this.elements = [];
            this.content = null;
            if (!level) {
                level =0;
            }
            this.level=level;
    },
            
    addAttribute:function(obj, attName, jpdlName ) {
        var attValue = obj[attName];
        if (attValue || attValue instanceof Number || attValue == "0") {
            if (!jpdlName) {jpdlName = attName;}
            this.attributes.push(jpdlName + '="' + Jpdl.Utils.escapeXML(attValue.toString()) + '"');
        }
    }, 
    
    setContent:function(content) {
        this.elements = [];
        this.content = content.escapeHTML();
    },
        
    
        
    addElement:function(obj, attName, jpdlName) {
        
        var field = obj[attName];
        if (field) {
            if (!jpdlName) {
                jpdlName = attName
            }
           
            if (field instanceof Array) {
                for(var i=0; i<field.length; i++) {
                    var xml = Jpdl.DefinitionNode.getXML(field[i], jpdlName, this.level);
                    this.elements.push(xml);
                }
            }
            else {
                var xml = Jpdl.DefinitionNode.getXML(field, jpdlName, this.level);
                this.elements.push(xml);
            }         
        }
    },
    
    
    
    
    addBounds:function(bounds) {
        this.addAttribute(bounds, "x");
        this.addAttribute(bounds, "y");
        this.addAttribute(bounds, "w", "width");
        this.addAttribute(bounds, "h", "height");
    },
       
    
        
    xml:function() {
        var ident = Jpdl.DefinitionNode.getIdent(this.level);
        
        var xml = ident + "<" + this.tagname + " " +   this.attributes.join(" ") + ">";
       
        
        if (this.elements.length > 0) {
            xml += "\n";
            xml += this.elements.join("\n");
            xml+= ident + "</" + this.tagname + ">\n";
        }
        else if (this.content) {
            xml+=this.content + "</" + this.tagname + ">\n";
        }
        //no content
        else {
             xml+="</" + this.tagname + ">\n";
        }
        return xml;
    }
}

Jpdl.Bounds = Class.create();

Jpdl.Bounds.prototype = {
    initialize: function(x, y, w, h) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
    } 
}

Jpdl.Bounds.instanciate = function(node) {
    var x = node.getAttribute("x"); 
    var y = node.getAttribute("y"); 
    var w = node.getAttribute("width"); 
    if (w == "-1") {
        w = 140;
    }
    var h = node.getAttribute("height");
    if (h == "-1") {
        h = 40;
    }
    
    return new Jpdl.Bounds(x * 1, y * 1, w * 1, h * 1); 
}
