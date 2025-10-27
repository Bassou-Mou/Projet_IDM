package fr.n7.Process2PetriNet;

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.emf.ecore.xmi.impl.XMIResourceFactoryImpl;

// SimplePDL 
import simplepdl.Process;
import simplepdl.ResourceUsage;
import simplepdl.SimplepdlFactory;
import simplepdl.SimplepdlPackage;
import simplepdl.WorkDefinition;
import simplepdl.WorkSequence;
import simplepdl.WorkSequenceType;

// PetriNet  
import fr.n7.PetriNet.*;
import fr.n7.PetriNet.PetriNet;
import fr.n7.PetriNet.PetriNetFactory;
import fr.n7.PetriNet.PetriNetPackage;
import fr.n7.PetriNet.Place;
import fr.n7.PetriNet.Transition;
import fr.n7.PetriNet.Arc;


// Java util imports
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

public class Process2petrinet {
	
    public static void main(String[] args) {
		// Chargement des packages afin de les enregistrer dans le registre d'Eclipse.
		SimplepdlPackage packageInstance1 = SimplepdlPackage.eINSTANCE;
		PetriNetPackage packageInstance2 = PetriNetPackage.eINSTANCE;
		
		// Enregistrer l'extension ".xmi" comme devant être ouverte à
		// l'aide d'un objet "XMIResourceFactoryImpl"
		Resource.Factory.Registry reg = Resource.Factory.Registry.INSTANCE;
		Map<String, Object> m = reg.getExtensionToFactoryMap();
		m.put("xmi", new XMIResourceFactoryImpl());
		
		// Créer un objet resourceSetImpl qui contiendra une ressource EMF (notre modèle)
		ResourceSet resSet = new ResourceSetImpl();
	
		// Charger la ressource (notre modèle petrinet)
		URI modelURI = URI.createURI("processsimple.xmi");
		Resource resource = resSet.getResource(modelURI, true);
		
		// Récupérer le premier élément du modèle (élément racine)
		Process process = (Process) resource.getContents().get(0);
		
	    // Creer instance petrinet
	    PetriNet petriNet = PetriNetFactory.eINSTANCE.createPetriNet();
	    petriNet.setName(process.getName() + "_petrinet");
	
	    // iterer sur tous les work definition et creer leur equivalent dans le modele PetriNet
	    for (Object element : process.getProcessElements()) {
	        // work definition?
	        if (element instanceof WorkDefinition) {
	            WorkDefinition wd = (WorkDefinition) element;
	            
	            createElementsPourWorkDefinition(wd, petriNet); //creer les 3places et 2 transition et les arc qui les relient equivalent a representer le processus
	            //gerer ressource

	        }
	    }
	    //Traiter les worksequence
	    for (Object element : process.getProcessElements()) {
	        if (element instanceof WorkSequence) {
	            WorkSequence ws = (WorkSequence) element;
	            createArcPourWorkSequence(ws, petriNet);
	        }
	    }
	 // sauvegarder le modele petrinet engendré
	    URI outputURI = URI.createFileURI("TransfModels/"+ process.getName() +"_petrinet.xmi");
	    Resource outputResource = resSet.createResource(outputURI);
	    outputResource.getContents().add(petriNet);

	    try {
	        outputResource.save(null);
	    } catch (Exception e) {
	        e.printStackTrace();
	    }
    }
    private static void createElementsPourWorkDefinition(WorkDefinition wd, PetriNet petriNet) {
        String name = wd.getName();

        // === Places ===
        Place ready = PetriNetFactory.eINSTANCE.createPlace();
        ready.setId(name + "_ready");
        ready.setTokenCount(1);
        petriNet.getPetrinetelements().add(ready);

        Place running = PetriNetFactory.eINSTANCE.createPlace();
        running.setId(name + "_running");
        running.setTokenCount(0);
        petriNet.getPetrinetelements().add(running);

        Place started = PetriNetFactory.eINSTANCE.createPlace();
        started.setId(name + "_started");
        started.setTokenCount(0);
        petriNet.getPetrinetelements().add(started);

        Place finished = PetriNetFactory.eINSTANCE.createPlace();
        finished.setId(name + "_finished");
        finished.setTokenCount(0);
        petriNet.getPetrinetelements().add(finished);

        // === Transitions ===
        Transition start = PetriNetFactory.eINSTANCE.createTransition();
        start.setId(name + "_start");
        start.setTimeMin(0);
        start.setTimeMax(1);
        petriNet.getPetrinetelements().add(start);

        Transition finish = PetriNetFactory.eINSTANCE.createTransition();
        finish.setId(name + "_finish");
        finish.setTimeMin(0);
        finish.setTimeMax(1);
        petriNet.getPetrinetelements().add(finish);

        // === Arcs ===
        // ready -> start
        Arc readyToStart = PetriNetFactory.eINSTANCE.createArc();
        readyToStart.setId(name + "_ready_to_start");
        readyToStart.setWeight(1);
        readyToStart.setSource(ready);
        readyToStart.setTarget(start);
        petriNet.getPetrinetelements().add(readyToStart);

        // start -> running
        Arc startToRunning = PetriNetFactory.eINSTANCE.createArc();
        startToRunning.setId(name + "_start_to_running");
        startToRunning.setWeight(1);
        startToRunning.setSource(start);
        startToRunning.setTarget(running);
        petriNet.getPetrinetelements().add(startToRunning);

        // start -> started (flag)
        Arc startToStarted = PetriNetFactory.eINSTANCE.createArc();
        startToStarted.setId(name + "_start_to_started");
        startToStarted.setWeight(1);
        startToStarted.setSource(start);
        startToStarted.setTarget(started);
        petriNet.getPetrinetelements().add(startToStarted);

        // running -> finish
        Arc runningToFinish = PetriNetFactory.eINSTANCE.createArc();
        runningToFinish.setId(name + "_running_to_finish");
        runningToFinish.setWeight(1);
        runningToFinish.setSource(running);
        runningToFinish.setTarget(finish);
        petriNet.getPetrinetelements().add(runningToFinish);

        // finish -> finished
        Arc finishToFinished = PetriNetFactory.eINSTANCE.createArc();
        finishToFinished.setId(name + "_finish_to_finished");
        finishToFinished.setWeight(1);
        finishToFinished.setSource(finish);
        finishToFinished.setTarget(finished);
        petriNet.getPetrinetelements().add(finishToFinished);

        // === Resource management ===
        for (ResourceUsage resource_usage : wd.getResourceusage()) {
            Place resource_place = PetriNetFactory.eINSTANCE.createPlace();
            resource_place.setId(name + "_" + resource_usage.getResource().getName());
            resource_place.setTokenCount(resource_usage.getResource().getStock());
            petriNet.getPetrinetelements().add(resource_place);

            Arc resource_usage_arc = PetriNetFactory.eINSTANCE.createArc();
            resource_usage_arc.setId(name + "_" + resource_usage.getResource().getName() + "_use");
            resource_usage_arc.setWeight(resource_usage.getQuantity());
            resource_usage_arc.setSource(resource_place);
            resource_usage_arc.setTarget(start);
            petriNet.getPetrinetelements().add(resource_usage_arc);

            Arc resource_retour = PetriNetFactory.eINSTANCE.createArc();
            resource_retour.setId(name + "_" + resource_usage.getResource().getName() + "_retour");
            resource_retour.setWeight(resource_usage.getQuantity());
            resource_retour.setSource(finish);
            resource_retour.setTarget(resource_place);
            petriNet.getPetrinetelements().add(resource_retour);
        }

    }

    private static void createArcPourWorkSequence(WorkSequence ws, PetriNet petriNet) {
        WorkDefinition pred = ws.getPredecessor();
        WorkDefinition succ = ws.getSuccessor();
        WorkSequenceType type = ws.getLinkType();
        
        String predName = pred.getName();
        String succName = succ.getName();
        String arcId = "";
        
        // on retrouve les arklink requises (equivalent pour worksequence s2s equivaut un read arc do wd1_started vers transition wd2_start par leurs id 
        Place predStarted = trouverPlaceById(petriNet, predName + "_started");
        Place predFinished = trouverPlaceById(petriNet, predName + "_finished");
        Transition succStart = trouverTransitionById(petriNet, succName + "_start");
        Transition succFinish = trouverTransitionById(petriNet, succName + "_finish");
        
        // Use ReadArc for WorkSequence connections (don't consume tokens)
        ReadArc readArc = PetriNetFactory.eINSTANCE.createReadArc();
        readArc.setWeight(1);  // Weight is 0 for read arcs - they don't consume tokens
        
        switch(type) {
            case START_TO_START:
                arcId = predName + "_started_to_" + succName + "_start";
                readArc.setId(arcId);
                readArc.setSource(predStarted);
                readArc.setTarget(succStart);
                break;
                
            case START_TO_FINISH:
                arcId = predName + "_started_to_" + succName + "_finish";
                readArc.setId(arcId);
                readArc.setSource(predStarted);
                readArc.setTarget(succFinish);
                break;
                
            case FINISH_TO_START:
                arcId = predName + "_finished_to_" + succName + "_start";
                readArc.setId(arcId);
                readArc.setSource(predFinished);
                readArc.setTarget(succStart);
                break;
                
            case FINISH_TO_FINISH:
                arcId = predName + "_finished_to_" + succName + "_finish";
                readArc.setId(arcId);
                readArc.setSource(predFinished);
                readArc.setTarget(succFinish);
                break;
        }
        
        petriNet.getPetrinetelements().add(readArc);
    }
    
    // trouver place par id
    private static Place trouverPlaceById(PetriNet petriNet, String id) {
        for (PetriNetElement element : petriNet.getPetrinetelements()) {
            if (element instanceof Place && element.getId().equals(id)) {
                return (Place) element;
            }
        }
        return null;
    }
    
    // trouver Transition par id
    private static Transition trouverTransitionById(PetriNet petriNet, String id) {
        for (PetriNetElement element : petriNet.getPetrinetelements()) {
            if (element instanceof Transition && element.getId().equals(id)) {
                return (Transition) element;
            }
        }
        return null;
    }
        



}
