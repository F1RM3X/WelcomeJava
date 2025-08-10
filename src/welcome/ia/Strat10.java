package welcome.ia;
import java.util.ArrayList;
import java.util.Collections;
import welcome.Jeu;
import welcome.Plan;
import welcome.Rue;
import welcome.Ville;
import welcome.utils.RandomSingleton;
import welcome.Travaux;
import welcome.Pioche;
import welcome.Joueur;
import welcome.utils.Couleur;

public class Strat10 extends Strat{
    
    //Explication de ma stratÃ©gie
    /* L'objectif principal est de faire les 3 plans et de construire le plus de parcs possible sur les rues 2 et 3.
       Je construis pour cela mes maisons en prioritÃ© sur la rue 3 puis sur la rue 2, en choisissant en prioritÃ© des parcs et des barriÃ¨res.
       Pour choisir oÃ¹ je place mes maisons dans la rue, j'attribue des valeurs de 2 Ã  14 Ã  mes cases et je prends celle dont 
       la valeur est la plus proche du numÃ©ro de la carte.
       Pour le placement des barriÃ¨res, je commence par la fin de la ville et je place les barriÃ¨res pour faire les lotissements, en essayant d'utiliser toutes les cases de la
       rue 3 puis de la rue 2.
       Enfin, je valorise les lotissements qui sont les plus demandÃ©s dans les plans. */
        
    //Variables
    
    int valinterim=-1;//permet de savoir quel numÃ©ro prendre dans choixNumero; test dans choixCombinaison pour avoir le numÃ©ro le plus intÃ©ressant (placable et Ã©levÃ©)
    int tour=0;//compteur de tour
    ArrayList<Integer> posbarriere= new ArrayList();//positions oÃ¹ l'on met les barriÃ¨res pour faire les objectifs
    int tabplan[];//tableau avec le nombre de plan Ã  faire par taille (indice est la taille-1)
    
    //Constructeur
    
    public Strat10(){
    }
    
    //Fonctions
    
    //retourne les places disponibles pour un numÃ©ro
    public ArrayList<Integer> placesdispo(int numero, Joueur joueur){
        int min; // Variable utile
        ArrayList<Integer> possibilite= new ArrayList(); //List des possibilitÃ©s ÃƒÂ  construire
        for(int i=0; i<3; i++){//Pour chaque rue
            min=joueur.ville.rues[i].taille-1; //on part de la fin
            while(min>=0  && (joueur.ville.rues[i].maisons[min].numero==-1 || joueur.ville.rues[i].maisons[min].numero > numero))
                min--; // on dÃ©crement le min tant qu'on a pas trouvÃ© un numÃ©ro <=
            if(min<0 || joueur.ville.rues[i].maisons[min].numero!=numero){
                min++;// On part de la case suivante
                while(min < joueur.ville.rues[i].taille && joueur.ville.rues[i].maisons[min].numero == -1){
                    possibilite.add((Integer)(min+ 100*i)); // on construit les possibilitÃ©s tant qu'on a des cases vides
                    min++;
                }       
            }
        }
        return possibilite;
    }
    
    //retourne la meilleure place pour la carte compte tenue de ma stratÃ©gie
    public int placement(int n, Ville v, ArrayList<Integer> placeValide){
        
        int res=-1;
        double temp=-1.;
        int compteur=-1;
        double var=-1;
        double ecart=10;
        for(int i=0;i<placeValide.size();i++){
            compteur+=1;//on parcourt les places valides et on gardera la meilleure
            temp=((int)placeValide.get(i)%100+1)*(12.3/v.rues[(int)placeValide.get(i)/100].taille)+1.3;//donne une valeur aux cases
            //on compare avec le numÃ©ro + on favorise les rues 3 puis 2
            if((int)placeValide.get(i)/100==0){
                var=Math.abs(n-temp);
            }
            if((int)placeValide.get(i)/100==1){
                var=Math.abs(n-temp)-2;
            }
            if((int)placeValide.get(i)/100==2){
                var=Math.abs(n-temp)-4;
            }
            if(var<=ecart){
                ecart=var;  
                res=compteur;
            }
        }
        
        return res;
    }
   
    //retourne un tableau avec indice-1=taille lotissement et val des cases = nb de ce type de lotissement Ã  construire pour faire les plans; valoriser ceux les plus prÃ©sents
    public int [] valorisation(Plan[] p, Ville v){
        int res[]= {0,0,0,0,0,0};
        ArrayList<Integer> plan= new ArrayList();
        for (int i=0; i<p.length;i++){//on recupere tte les tailles de lotissement des plans
            for (int j=0;j<p[i].tailleLotissements.length;j++){
                plan.add(p[i].tailleLotissements[j]);
            }
        }
        Collections.sort(plan);
        for (int i=0;i<plan.size();i++){//on cree le tableau souhaitÃ©
            res[plan.get(i)-1]+=1;
        }
        return res;
    }
    
    //retourne la position des barriÃ¨res Ã  placer pour faire les plans
    public ArrayList<Integer> barrieres(Plan[] p){
        int lastbarriere=212;//position de la derniÃ¨re barriÃ¨re placÃ©e
        int sauvbarriere2=-1;//position derniÃ¨re barriÃ¨re placÃ©e rue 3
        int sauvbarriere1=-1;//position derniÃ¨re barriÃ¨re placÃ©e rue 2
        ArrayList<Integer> plan= new ArrayList();//taille des lotissements Ã  construire
        ArrayList<Integer> res= new ArrayList();//position des barriÃ¨res Ã  placer
        
        for (int i=0; i<p.length;i++){//on rÃ©cupÃ¨re les tailles des lotissements Ã  faire pour les plans
            for (int j=0;j<p[i].tailleLotissements.length;j++){
                plan.add(p[i].tailleLotissements[j]);
            }
        }
        Collections.sort(plan);
        
        //on essaye de placer les barrieres pour chaque lotissement
        //on verifie avec la position de la derniere barriÃ¨re si on peut faire le lotissement sur la rue sinon on la met sur celle du dessus
        //on veut completer les rues du bas donc on teste de placer des lotissements si il reste de la place sur les rues du bas
        for (int i=plan.size()-1; i>=0;i--){
            if(sauvbarriere2-plan.get(i)>200){
                res.add(sauvbarriere2-plan.get(i));
                sauvbarriere2=sauvbarriere2-plan.get(i);
            }
            else if(sauvbarriere2-plan.get(i)==200){
                sauvbarriere2=200;
            }
            else if(sauvbarriere1-plan.get(i)>100){
                res.add(sauvbarriere1-plan.get(i));
                sauvbarriere1=sauvbarriere1-plan.get(i);
            }
            else if(sauvbarriere1-plan.get(i)==100){
                sauvbarriere1=100;
            }
            else if(lastbarriere>200){
                if(lastbarriere-plan.get(i)>200){
                    res.add(lastbarriere-plan.get(i));
                    lastbarriere=lastbarriere-plan.get(i); 
                }
                else if(lastbarriere-plan.get(i)==200){
                    lastbarriere=111;
                }
                else{
                    sauvbarriere2=lastbarriere;
                    lastbarriere=111;
                    res.add(lastbarriere-plan.get(i));
                    lastbarriere=lastbarriere-plan.get(i);
                }
            }
            else if(lastbarriere>100){
                if(lastbarriere-plan.get(i)>100){
                    res.add(lastbarriere-plan.get(i));
                    lastbarriere=lastbarriere-plan.get(i); 
                }
                else if(lastbarriere-plan.get(i)==100){
                    lastbarriere=10;
                }
                else{
                    sauvbarriere1=lastbarriere;
                    lastbarriere=10;
                    res.add(lastbarriere-plan.get(i));
                    lastbarriere=lastbarriere-plan.get(i);
                }
            }
            else{
                if(lastbarriere-plan.get(i)>0){
                    res.add(lastbarriere-plan.get(i));
                    lastbarriere=lastbarriere-plan.get(i); 
                }
                else if(lastbarriere-plan.get(i)==0){
                    lastbarriere=0;
                }
            }
        }
        
        return res;
    
    }
    
    //Choix
    
    @Override
    public String nomVille(){
        return "Boston";
    }
    
    @Override
    public String nomJoueur(){
        return "FIRMIN, Maxence";
    }
    
    @Override
    public int choixCombinaison(Jeu j, int joueur){
        int res=-1;
        
        tour+=1;
        if(tour==1){
            posbarriere=barrieres(j.plans);
            tabplan=valorisation(j.plans,j.joueurs[0].ville);
        }
        
        ArrayList<Integer> placable= new ArrayList<>();//liste emplacement dispo
        int[] numero= new int[]{0,0,0};
        int [] action = new int[]{0,0,0};
        int [] pref= new int[]{-1,-1,-1};//preference action
        int interim=0;
        
        
        for(int i=0;i<j.numeros.length;i++){
            action[i]=((Travaux)j.actions[i].top()).getAction();// 0 piscine; 1 interim; 2 bis; 3 parc; 4 agent; 5 barriere
            numero[i]= ((Travaux)j.numeros[i].top()).getNumero();
            placable= placesdispo(numero[i], j.joueurs[joueur]);
            if(action[i]==1){//si la carte est un interim, on teste les 5 valeurs
                for (int k=numero[i]-2;k<=numero[i]+2;k++){
                    placable= placesdispo(k, j.joueurs[joueur]);
                    if(!placable.isEmpty()){
                        interim=1;
                        valinterim=k; 
                    }
                }
            }
            if((!placable.isEmpty())||(interim==1)){
                interim=0;
                //barriere
                if (action[i]==5){
                    pref[i]=6;
                    if(posbarriere.isEmpty()){
                        pref[i]=3;//quand on a placÃ© toutes les barriÃ¨res pour les plans, on en veut moins
                    }
                }
                //agent
                if (action[i]==4){
                    pref[i]=5;
                }
                //parc
                if (action[i]==3){
                    pref[i]=7;
                    if((j.joueurs[joueur].ville.nbParcs[2]>=j.joueurs[joueur].ville.maxParcs[2])&&(j.joueurs[joueur].ville.nbParcs[1]>=j.joueurs[joueur].ville.maxParcs[1])){
                        pref[i]=4;//si les 2 rues du bas sont complÃ©tÃ©es, on veut moins de parcs
                    }
                }
                //interim
                if (action[i]==1){
                    pref[i]=1;
                }
                //piscine
                if (action[i]==0){
                    pref[i]=2;
                }
                //bis
                if (action[i]==2){
                    pref[i]=0;
                }
            }  
        }
        
        int max=-1;
        for (int i=0;i<pref.length;i++){//on choisit la carte avec l'action prÃ©fÃ©rÃ©e
            if ((pref[i]>=max)){
                max=pref[i];
                res=i;
            }
        }
        
        //aleatoire si res n'est pas dans le bon intervalle
        if(res<0 || res>2)
            res=RandomSingleton.getInstance().nextInt(3);
        
        return res;
    }
    
    @Override
    public int choixBis(Jeu j, int joueur, ArrayList<Integer> placeValide){
        int res=-1;
        
        res=placeValide.size()-1;//prend l'emplacement le plus Ã  droite du tableau, plus susceptible de remplir un lotissement
        
        //aleatoire si res n'est pas dans le bon intervalle
        if(res<0 || res>placeValide.size()-1)
            res=RandomSingleton.getInstance().nextInt(placeValide.size());
        
        return res;
    }

    @Override
    public int choixEmplacement(Jeu j, int joueur, int numero, ArrayList<Integer> placeValide){
        int res=-1;
        
        res= placement(numero,j.joueurs[0].ville,placeValide);//place le numÃ©ro
        
        //aleatoire si res n'est pas dans le bon intervalle
        if(res<0 || res>placeValide.size()-1)
            res=RandomSingleton.getInstance().nextInt(placeValide.size());
        
       return res;
    }
    
    @Override
    public int choixNumero(Jeu j, int joueur, int numero){
        int res=-1;
        
        res=valinterim;//dÃ©terminÃ© dans choixCombinaison, numÃ©ro le plus interessant
        valinterim=-1;//rÃ©initialise
        
        //aleatoire si res n'est pas dans le bon intervalle
        if((res<(numero-2) || res>(numero+2)) || res<0)
            res=Math.max(0, RandomSingleton.getInstance().nextInt(5) + numero - 2) ;
        
        return res;
    }

    @Override
    public int valoriseLotissement(Jeu j, int joueur){        
        int res=-1;
        int valmax=-1;
        
        for (int i=0; i<tabplan.length;i++){
            if(j.joueurs[joueur].ville.avancementPrixLotissement[i]==j.joueurs[joueur].ville.maxAvancement[i]){
                tabplan[i]=0;//on le vide si on a atteint le max de l'avancement
            }
            if(tabplan[i]>=valmax&& j.joueurs[joueur].ville.avancementPrixLotissement[i]<j.joueurs[joueur].ville.maxAvancement[i]){
                res=i+1;//valorise lotissements les plus prÃ©sents
                valmax=tabplan[i];
            }
        }
        
        //aleatoire si res n'est pas dans le bon intervalle
        if(res<1 || res>6)
            res=RandomSingleton.getInstance().nextInt(6)+1;
        
        return res;
    }

    @Override
    public int choixBarriere(Jeu j, int joueur,  ArrayList<Integer> placeValide){
        int res=0;
        
        if(!posbarriere.isEmpty()){//s'il reste encore des barriÃ¨res Ã  placer pour les plans
            res=placeValide.indexOf(posbarriere.get(0));//place la barriÃ¨re au bon emplacement
            posbarriere.remove(0);
        }
        
        //aleatoire si res n'est pas dans le bon intervalle
        if(res<0 || res>placeValide.size()-1)
            res=RandomSingleton.getInstance().nextInt(placeValide.size());
        
        return res;
    }
 
    @Override
    public boolean validePlan(Jeu j, int joueur, int plan) {
        boolean res = true;
        
        return res;
    }
    
    @Override
    public void resetStrat(){
    valinterim=-1;
    posbarriere= new ArrayList();
    tour=0;
    for (int i=0; i<tabplan.length;i++){
        tabplan[i]=0;
    }
    };
}
