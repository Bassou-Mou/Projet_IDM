package fr.n7.PetriNet.validation;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;

import fr.n7.PetriNet.PetriNetPackage;
import fr.n7.PetriNet.PetriNetElement;
import fr.n7.PetriNet.Place;
import fr.n7.PetriNet.Transition;
import fr.n7.PetriNet.Arc;
import fr.n7.PetriNet.ArcLink;
import fr.n7.PetriNet.ReadArc;
import fr.n7.PetriNet.util.PetriNetSwitch;

/**
 * Réalise la validation d'un EObject issu de PetriNet (en théorie, d'un PetriNet).
 * Cet classe visite le modèle et utilise les caseXXX pour rediriger l'algo vers la
 * bonne méthode.
 * Attention, lorsqu'une classe est un parent il faut aller faire la visite des enfants
 * manuellement (cf. casePetriNet typiquement).
 * 
 * La classe Switch exige un paramètre de généricité (et gère une partie de la visite à
 * base de comparaison à null). Ici le paramètre est un booléen mais en réalité on ne
 * s'en sert pas...
 * 
 * @author Labiade Omar
 * @version 0.1
 */
public class PetriNetValidator extends PetriNetSwitch<Boolean> {
	/**
	 * Expression régulière qui correspond à un identifiant bien formé.
	 */
	private static final String IDENT_REGEX = "^[A-Za-z_][A-Za-z0-9_]*$";
	
	/**
	 * Résultat de la validation (état interne réinitialisé à chaque nouvelle validation).
	 */
	private ValidationResult result = null;
	
	/**
	 * Construire un validateur
	 */
	public PetriNetValidator() {}
	
	/**
	 * Lancer la validation et compiler les résultats dans un ValidationResult.
	 * Cette méthode se charge de créer un résultat de validation vide puis de
	 *  visiter les PetriNet présents dans la ressource.
	 * @param resource resource à valider
	 * @return résultat de validation
	 */
	public ValidationResult validate(Resource resource) {
		this.result = new ValidationResult();
		
		for (EObject object : resource.getContents()) {
			this.doSwitch(object);
		}
		
		return this.result;
	}

	/**
	 * Méthode appelée lorsque l'objet visité est un PetriNet.
	 * Cet méthode amorce aussi la visite des éléments enfants.
	 * @param object élément visité
	 * @return résultat de validation (null ici, ce qui permet de poursuivre la visite
	 * vers les classes parentes, le cas échéant)
	 */
	@Override
	public Boolean casePetriNet(fr.n7.PetriNet.PetriNet object) {
		// Contraintes sur PetriNet
		this.result.recordIfFailed(
				object.getName() != null && !object.getName().trim().isEmpty(), 
				object, 
				"Le nom du PetriNet ne doit pas être vide");
		
		// Visite des éléments du réseau
		for (PetriNetElement element : object.getPetrinetelements()) {
			this.doSwitch(element);
		}
		
		return null;
	}

	/**
	 * Méthode appelée lorsque l'objet visité est un PetriNetElement (ou un sous type).
	 * @param object élément visité
	 * @return résultat de validation (null ici, ce qui permet de poursuivre la visite
	 * vers les classes parentes, le cas échéant)
	 */
	@Override
	public Boolean casePetriNetElement(PetriNetElement object) {
		// Contrainte: ID non vide et bien formé
		this.result.recordIfFailed(
				object.getId() != null && object.getId().matches(IDENT_REGEX), 
				object, 
				"L'identifiant de l'élément ne respecte pas les conventions Java");
		
		// Contrainte: ID unique dans le réseau
		this.result.recordIfFailed(
				object.getPetriNet().getPetrinetelements().stream()
					.filter(e -> e != object)
					.noneMatch(e -> e.getId().equals(object.getId())),
				object, 
				"L'identifiant de l'élément (" + object.getId() + ") n'est pas unique");
		
		return null;
	}

	/**
	 * Méthode appelée lorsque l'objet visité est une Place.
	 * @param object élément visité
	 * @return résultat de validation (null ici, ce qui permet de poursuivre la visite
	 * vers les classes parentes, le cas échéant)
	 */
	@Override
	public Boolean casePlace(Place object) {
		// Contrainte: TokenCount non négatif
		this.result.recordIfFailed(
				object.getTokenCount() >= 0, 
				object, 
				"Le nombre de jetons dans la place doit être non négatif");
	    // contrainte: Une place doit avoir au moins un arc entrant ou sortant
	    boolean hasConnections = !object.getArcEntrant().isEmpty() || !object.getArcSortant().isEmpty();
	    this.result.recordIfFailed(hasConnections,
	            object,
	            "La place doit être connectée à au moins une transition");
		return null;
	}

	/**
	 * Méthode appelée lorsque l'objet visité est une Transition.
	 * @param object élément visité
	 * @return résultat de validation (null ici, ce qui permet de poursuivre la visite
	 * vers les classes parentes, le cas échéant)
	 */
	@Override
	public Boolean caseTransition(Transition object) {
		// Contrainte: timeMin <= timeMax
		this.result.recordIfFailed(
				object.getTimeMin() <= object.getTimeMax(), 
				object, 
				"Le temps minimum (" + object.getTimeMin() + ") ne peut pas être supérieur au temps maximum (" + object.getTimeMax() + ")");
		
		// Contrainte: temps non négatifs
		this.result.recordIfFailed(
				object.getTimeMin() >= 0 && object.getTimeMax() >= 0, 
				object, 
				"Les temps doivent être non négatifs");
	    // contrainte: Une transition doit avoir au moins un arc entrant ou sortant
	    boolean hasConnections = !object.getArcEntrant().isEmpty() || !object.getArcSortant().isEmpty();
	    this.result.recordIfFailed(hasConnections,
	            object,
	            "La transition doit être connectée à au moins une place");
		
		return null;
	}

	/**
	 * Méthode appelée lorsque l'objet visité est un Arc.
	 * @param object élément visité
	 * @return résultat de validation (null ici, ce qui permet de poursuivre la visite
	 * vers les classes parentes, le cas échéant)
	 */
	@Override
	public Boolean caseArc(Arc object) {
		// Contrainte: poids positif
		this.result.recordIfFailed(
				object.getWeight() > 0, 
				object, 
				"Le poids de l'arc doit être strictement positif");
		
		// Contrainte: source et target différents
		//this.result.recordIfFailed(
		//		!object.getSource().equals(object.getTarget()), 
		//		object, 
		//		"L'arc ne peut pas relier un élément à lui-même");
		// Contrainte: source et target de type differents (plus generale)
		ArcLink source = object.getSource();
		ArcLink target = object.getTarget();
		boolean ontmemetype = source.getClass() == target.getClass();
		this.result.recordIfFailed(!ontmemetype,
				object,
				source.getId() + "et" + target.getId() + "sont de même type");
		
		return null;
	}

	/**
	 * Méthode appelée lorsque l'objet visité est un ReadArc.
	 * @param object élément visité
	 * @return résultat de validation (null ici, ce qui permet de poursuivre la visite
	 * vers les classes parentes, le cas échéant)
	 */
	@Override
	public Boolean caseReadArc(ReadArc object) {
		// Appliquer les mêmes contraintes que pour un Arc normal? 
		return caseArc(object);
	}

	/*
	 * Cas par défaut, lorsque l'objet visité ne correspond pas à un des autres cas.
	 * Cette méthode est aussi appelée lorsqu'une méthode renvoie null (comme une sorte de
	 * fallback).
	 * On pourrait implémenter le switch différemment, en ne renvoyant null dans les autres
	 * méthodes que si la contrainte ne sert à rien, et se servir de cette méthode pour
	 * identifier les éléments étrangers (qui de toute façon ne doivent pas exister).
	 * C'est aussi la méthode appelée si on ne redéfini pas un des caseXXX.
	 * @param object objet visité
	 * @return résultat, null ici
	 */
	@Override
	public Boolean defaultCase(EObject object) {
		return null;
	}
}