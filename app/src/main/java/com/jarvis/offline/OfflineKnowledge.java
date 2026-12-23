package com.jarvis.offline;

import java.text.Normalizer;
import java.util.Locale;

/** Compact curated French offline knowledge pack. It is a lookup corpus, not a generative AI model. */
public final class OfflineKnowledge {
    private OfflineKnowledge() {}
    private static final String[][] DATA = {
      {"photosynthese|chlorophylle|plante|vegetal","La photosynthèse est le processus par lequel les plantes, algues et certaines bactéries utilisent l'énergie lumineuse pour fabriquer de la matière organique à partir de CO₂ et d'eau. Chez les plantes, elle a lieu principalement dans les chloroplastes. Bilan simplifié : 6 CO₂ + 6 H₂O + lumière → C₆H₁₂O₆ + 6 O₂."},
      {"respiration cellulaire|mitochondrie|atp","La respiration cellulaire transforme l'énergie chimique des nutriments en ATP, forme directement utilisable par la cellule. Chez les eucaryotes, la glycolyse commence dans le cytoplasme et les étapes suivantes se déroulent surtout dans les mitochondries."},
      {"mitose|division cellulaire","La mitose est une division du noyau qui répartit les chromosomes dupliqués et conduit généralement à deux cellules filles ayant le même nombre de chromosomes que la cellule mère."},
      {"meiose|gamete|reproduction sexuee","La méiose comporte deux divisions successives après une seule réplication de l'ADN. Elle produit généralement quatre cellules haploïdes et contribue à la diversité génétique."},
      {"adn|acide desoxyribonucleique|gene|genetique","L'ADN est une molécule constituée de deux brins complémentaires. Les bases sont A, T, C et G. Un gène est une portion d'ADN dont l'expression contribue à produire un ARN fonctionnel ou une protéine."},
      {"arn|acide ribonucleique","L'ARN est généralement constitué d'un seul brin et utilise les bases A, U, C et G. Il intervient notamment dans l'expression des gènes, la synthèse des protéines et la régulation cellulaire."},
      {"cellule|membrane|cytoplasme","La cellule est l'unité structurale et fonctionnelle de base du vivant. Elle possède une membrane plasmique, du cytoplasme et du matériel génétique. Les cellules eucaryotes ont un noyau; les procaryotes n'en ont pas."},
      {"bacterie|bacteries|procaryote","Les bactéries sont des organismes unicellulaires procaryotes. Elles ne possèdent pas de noyau entouré d'une membrane. Certaines sont utiles, d'autres peuvent provoquer des maladies."},
      {"virus|infection|vaccin","Un virus est un agent infectieux qui doit utiliser une cellule hôte pour se multiplier. Les antibiotiques agissent contre les bactéries, pas contre les virus. Les vaccins entraînent le système immunitaire à reconnaître un agent infectieux."},
      {"evolution|selection naturelle|darwin","L'évolution biologique correspond aux changements héréditaires des populations au fil des générations. La sélection naturelle est l'un des mécanismes : les traits qui favorisent la reproduction peuvent devenir plus fréquents dans un environnement donné."},
      {"ecosysteme|chaine alimentaire|biodiversite","Un écosystème comprend les êtres vivants d'un milieu, leurs interactions et les facteurs physiques. Une chaîne alimentaire représente un transfert de matière et d'énergie entre organismes; les réseaux alimentaires sont généralement plus complexes."},
      {"eau|h2o|molecule eau","Une molécule d'eau H₂O contient deux atomes d'hydrogène et un atome d'oxygène. L'eau est un excellent solvant pour de nombreuses substances ioniques ou polaires et joue un rôle essentiel dans les organismes."},
      {"atome|electron|proton|neutron","Un atome contient un noyau composé de protons et généralement de neutrons, entouré d'électrons. Le nombre de protons définit l'élément chimique; le nombre de neutrons peut varier entre isotopes."},
      {"tableau periodique|element chimique|mendeleiev","Le tableau périodique classe les éléments par numéro atomique croissant. Les éléments d'une même colonne ont souvent des propriétés chimiques apparentées, liées à leur configuration électronique."},
      {"liaison chimique|covalente|ionique","Une liaison ionique résulte principalement de l'attraction entre ions de charges opposées. Une liaison covalente correspond au partage d'une ou plusieurs paires d'électrons entre atomes."},
      {"acide|base|ph|acidite","Le pH caractérise l'acidité d'une solution aqueuse. À 25 °C, une solution neutre a un pH proche de 7; une solution acide a un pH inférieur et une solution basique un pH supérieur. La valeur dépend de la température et du milieu."},
      {"reaction chimique|reactif|produit","Une réaction chimique transforme des réactifs en produits par réorganisation des atomes. Dans un système fermé, les atomes sont conservés : une équation chimique doit être équilibrée."},
      {"mole|nombre avogadro|quantite matiere","La mole est l'unité SI de quantité de matière. Une mole contient exactement 6,02214076 × 10²³ entités élémentaires, nombre appelé constante d'Avogadro."},
      {"gravite|gravitation|newton","La gravitation est l'interaction attractive entre les corps ayant une masse. Dans la théorie de Newton, la force entre deux masses est proportionnelle au produit des masses et inversement proportionnelle au carré de leur distance."},
      {"lois newton|mouvement|inertie|force","Les trois lois de Newton décrivent le mouvement : inertie, relation entre force résultante et accélération (ΣF = ma), et forces mutuelles égales et opposées agissant sur deux corps différents."},
      {"vitesse|acceleration|mouvement","La vitesse décrit la variation de position par unité de temps. L'accélération décrit la variation de vitesse par unité de temps. En mouvement rectiligne uniforme, la vitesse est constante et l'accélération est nulle."},
      {"energie|conservation energie|cinétique|potentielle","L'énergie est une grandeur qui caractérise la capacité d'un système à produire des transformations. Dans un système isolé, l'énergie totale se conserve, même si elle change de forme."},
      {"electricite|courant|tension|ohm","Le courant électrique correspond à un déplacement ordonné de charges. La tension est une différence de potentiel. Pour un conducteur ohmique à température constante, la loi d'Ohm est U = R × I."},
      {"ondes|frequence|longueur onde","Une onde est une perturbation qui se propage en transportant de l'énergie sans transport global de matière. La relation entre célérité, fréquence et longueur d'onde est v = λ × f."},
      {"lumiere|vitesse lumiere|optique","Dans le vide, la lumière se propage à exactement 299 792 458 mètres par seconde. La lumière visible est une partie du spectre électromagnétique."},
      {"relativite|einstein|e mc2","La relativité restreinte décrit notamment les relations entre espace, temps et mouvement à vitesse élevée. La formule E = mc² exprime l'équivalence entre masse et énergie au repos."},
      {"big bang|origine univers|cosmologie","Le modèle cosmologique du Big Bang décrit l'évolution de l'Univers observable depuis un état ancien extrêmement chaud et dense, il y a environ 13,8 milliards d'années. Il ne s'agit pas d'une explosion ordinaire dans un espace vide préexistant."},
      {"systeme solaire|planete|terre|soleil","Le système solaire comprend le Soleil, huit planètes, leurs satellites et de nombreux petits corps. La Terre est la troisième planète à partir du Soleil."},
      {"lune|phases lune|satellite naturel","La Lune est le satellite naturel de la Terre. Ses phases proviennent de la portion éclairée visible depuis la Terre, selon la position relative du Soleil, de la Terre et de la Lune."},
      {"climat|effet serre|rechauffement climatique","La météo décrit l'état de l'atmosphère à court terme; le climat décrit des statistiques sur de longues périodes. L'augmentation des gaz à effet de serre d'origine humaine renforce le réchauffement global."},
      {"mathematiques|mathematique|calcul|algebre","Les mathématiques étudient notamment les nombres, structures, espaces et changements. L'algèbre manipule des symboles et des relations; l'analyse étudie les limites, dérivées, intégrales et séries."},
      {"pythagore|triangle rectangle|hypotenuse","Dans un triangle rectangle, le carré de la longueur de l'hypoténuse est égal à la somme des carrés des deux autres côtés : a² + b² = c²."},
      {"equation second degre|quadratique|discriminant","Pour ax² + bx + c = 0 avec a ≠ 0, le discriminant est Δ = b² − 4ac. Si Δ est positif, il y a deux racines réelles; s'il est nul, une racine double; s'il est négatif, aucune racine réelle."},
      {"derivee|derivation|taux variation","La dérivée d'une fonction mesure son taux de variation instantané. Elle correspond à la pente de la tangente lorsque celle-ci existe. Par exemple, la dérivée de xⁿ est n xⁿ⁻¹."},
      {"integrale|primitive|aire","Une intégrale définie mesure une accumulation algébrique. Si F est une primitive de f, alors l'intégrale de f entre a et b vaut F(b) − F(a), sous les conditions usuelles du théorème fondamental."},
      {"probabilite|statistique|moyenne","Une probabilité mesure la possibilité d'un événement entre 0 et 1. La moyenne arithmétique est la somme des valeurs divisée par leur nombre; elle peut être sensible aux valeurs extrêmes."},
      {"pourcentage|proportion|fraction","Pour calculer p % d'une quantité N, on calcule N × p / 100. Une fraction a/b représente a divisé par b, avec b non nul."},
      {"ordinateur|processeur|ram|memoire vive","Le processeur exécute des instructions. La RAM est une mémoire de travail rapide mais volatile : son contenu est généralement perdu à l'arrêt. Le stockage conserve les fichiers même sans alimentation."},
      {"internet|web|tcp ip|reseau","Internet est un réseau mondial de réseaux utilisant notamment la suite de protocoles TCP/IP. Le Web est un service d'Internet qui permet d'accéder à des ressources reliées par des URL."},
      {"intelligence artificielle|apprentissage automatique|machine learning","L'intelligence artificielle regroupe des techniques permettant à des systèmes d'effectuer des tâches comme classer, reconnaître, prédire ou générer. L'apprentissage automatique ajuste un modèle à partir d'exemples; ses réponses doivent être vérifiées."},
      {"algorithme|programmation|code","Un algorithme est une suite finie d'étapes définies pour résoudre un problème. Un programme exprime un algorithme dans un langage que l'ordinateur peut exécuter."},
      {"mot de passe|cybersecurite|securite informatique","Pour sécuriser un compte, utilise un mot de passe long et unique, active l'authentification à deux facteurs, garde les appareils à jour et ne partage jamais les codes de connexion."},
      {"democratie|republique|politique","La démocratie est un système dans lequel le pouvoir politique dépend du peuple, directement ou par des représentants. Une république est un régime où la fonction de chef d'État n'est généralement pas héréditaire; les deux notions ne sont pas synonymes."},
      {"cameroun|yaounde|douala|afrique centrale","Le Cameroun est un pays d'Afrique centrale et occidentale. Sa capitale politique est Yaoundé; Douala est son principal centre économique et portuaire. Le pays possède plusieurs régions et une grande diversité linguistique et culturelle."},
      {"francais|grammaire|nom verbe adjectif","En grammaire française, le nom désigne notamment une personne, un lieu ou une chose; le verbe exprime généralement une action ou un état; l'adjectif apporte une précision sur un nom."},
      {"bonjour espagnol|espagnol hola|hola","En espagnol, « bonjour » se traduit couramment par « hola ». Pour saluer selon le moment de la journée, on utilise aussi « buenos días », « buenas tardes » ou « buenas noches »."},
      {"bonjour anglais|anglais hello|hello","En anglais, « bonjour » se traduit généralement par « hello » ou « good morning » selon le contexte et le moment de la journée."},
      {"bonjour allemand|allemand guten tag","En allemand, une formule courante pour dire « bonjour » est « Guten Tag ». « Hallo » est également une salutation informelle."},
      {"bonjour italien|italien buongiorno","En italien, « buongiorno » signifie « bonjour » et s'emploie principalement pendant la journée. « Ciao » est informel."}
    };

    private static String norm(String s) {
        return Normalizer.normalize(s.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
            .replaceAll("\\p{M}+", "").replaceAll("[^a-z0-9 ]", " ")
            .replaceAll("\\s+", " ").trim();
    }
    private static boolean close(String a,String b) {
        if(a.equals(b)) return true;
        if(a.length()<5 || b.length()<5 || Math.abs(a.length()-b.length())>1) return false;
        int i=0,j=0,edits=0;
        while(i<a.length()&&j<b.length()) {
            if(a.charAt(i)==b.charAt(j)){i++;j++;}
            else {edits++;if(edits>1)return false;if(a.length()>b.length())i++;else if(b.length()>a.length())j++;else{i++;j++;}}
        }
        if(i<a.length()||j<b.length())edits++;
        return edits<=1;
    }
    public static String answer(String query) {
        String q=norm(query);
        if(q.isEmpty())return null;
        String[] words=q.split(" ");
        String best=null;int bestScore=0;boolean tie=false;
        for(String[] row:DATA) {
            String[] aliases=row[0].split("\\|");int score=0;
            for(String alias:aliases) {
                String a=norm(alias);
                if(q.equals(a)||(" "+q+" ").contains(" "+a+" "))return row[1];
                String[] terms=a.split(" ");
                int local=0;
                for(String term:terms) {
                    if(term.length()<3)continue;
                    for(String word:words)if(close(word,term)){local++;break;}
                }
                score=Math.max(score,local);
            }
            if(score>bestScore){bestScore=score;best=row[1];tie=false;}
            else if(score==bestScore&&score>0)tie=true;
        }
        return bestScore>=2&&!tie?best:null;
    }
    public static int size(){return DATA.length;}
}