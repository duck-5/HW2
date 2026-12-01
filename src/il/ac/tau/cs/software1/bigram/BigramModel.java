package il.ac.tau.cs.software1.bigram;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;

public class BigramModel {
    public static final int MAX_VOCABULARY_SIZE = 14500;
    public static final String VOC_FILE_SUFFIX = ".voc";
    public static final String COUNTS_FILE_SUFFIX = ".counts";
    public static final String SOME_NUM = "some_num";
    public static final int ELEMENT_NOT_FOUND = -1;

    String[] mVocabulary;
    int[][] mBigramCounts;

    // DO NOT CHANGE THIS !!!
    public void initModel(String fileName) throws IOException {
        mVocabulary = buildVocabularyIndex(fileName);
        mBigramCounts = buildCountsArray(fileName, mVocabulary);
    }

    ///////////////////////////////////////////////////////////////////////////
    // Helper methods - already implemented for you. Use them!
    ///////////////////////////////////////////////////////////////////////////

    /*
     * Converts a single token (a whitespace-free piece of text from the file)
     * into the form in which it is stored in the vocabulary:
     *   - a token with at least one English letter  -> the token in lowercase
     *   - a token made only of digits (an integer)  -> SOME_NUM
     *   - anything else is not a legal word         -> null
     *
     * @pre: token != null
     */
    public static String normalizeWord(String token) {
        boolean hasLetter = false;
        boolean allDigits = !token.isEmpty();
        for (int i = 0; i < token.length(); i++) {
            char c = token.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
                hasLetter = true;
            }
            if (c < '0' || c > '9') {
                allDigits = false;
            }
        }
        if (hasLetter) {
            return token.toLowerCase(Locale.ROOT);
        }
        if (allDigits) {
            return SOME_NUM;
        }
        return null;
    }

    /*
     * @pre: vocabulary != null
     * @post: $ret = the index of word in vocabulary, or ELEMENT_NOT_FOUND if
     * word is null or does not appear in it
     */
    public static int findIndex(String[] vocabulary, String word) {
        if (word == null) {
            return ELEMENT_NOT_FOUND;
        }
        for (int i = 0; i < vocabulary.length; i++) {
            if (word.equals(vocabulary[i])) {
                return i;
            }
        }
        return ELEMENT_NOT_FOUND;
    }

    ///////////////////////////////////////////////////////////////////////////
    // Questions 1 - 5: implement these
    ///////////////////////////////////////////////////////////////////////////

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public String[] buildVocabularyIndex(String fileName) throws IOException { // Question 1
        String[] vocabularyIndex = new String[BigramModel.MAX_VOCABULARY_SIZE];
        File vocabularyFile = new File(fileName);
        BufferedReader vocabularyReader = new BufferedReader(new FileReader(vocabularyFile));
        int num_words = 0;
        String line;
        while (num_words < BigramModel.MAX_VOCABULARY_SIZE){
            line = vocabularyReader.readLine();
            if (line == null)
                break;
            String[] tokens = line.trim().split("\\s+");
            for(String token : tokens){
                token = normalizeWord(token);
                if (token != null && findIndex(vocabularyIndex, token) == ELEMENT_NOT_FOUND){
                    vocabularyIndex[num_words] = token;
                    num_words++;
                    if (num_words == BigramModel.MAX_VOCABULARY_SIZE)
                        break;
                }

            }
        }
        vocabularyReader.close();
        String[] tight = new String[num_words];
        int i = 0;
        for (String token : vocabularyIndex){
            if (token == null)
                break;
            tight[i] = token;
            i++;
        }
        return tight;
         
    }

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public int[][] buildCountsArray(String fileName, String[] vocabulary) throws IOException { // Question 2
        int[][] vocount = new int[vocabulary.length][vocabulary.length];
        File vocabularyFile = new File(fileName);
        BufferedReader vocabularyReader = new BufferedReader(new FileReader(vocabularyFile));
        String line;
        while (true){
            line = vocabularyReader.readLine();

            if (line == null)
                break;
            String[] tokens = line.trim().split("\\s+");
            for (int ahhh = 0; ahhh < tokens.length-1; ahhh ++){
                String token1 = normalizeWord(tokens[ahhh]);
                String token2 = normalizeWord(tokens[ahhh+1]);
                int idx1 = findIndex(vocabulary, token1);
                int idx2 = findIndex(vocabulary, token2);
                if (idx1 != ELEMENT_NOT_FOUND && idx2 != ELEMENT_NOT_FOUND){
                    vocount[idx1][idx2] ++;
                }   
            }
        }
        vocabularyReader.close();
        return vocount;
         
    }

    /*
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: fileName is a legal file path
     */
    public void saveModel(String fileName) throws IOException { // Question 3
        FileWriter fr1 = new FileWriter(fileName + VOC_FILE_SUFFIX);
        BufferedWriter br1 = new BufferedWriter(fr1);
        FileWriter fr2 = new FileWriter(fileName + COUNTS_FILE_SUFFIX);
        BufferedWriter br2 = new BufferedWriter(fr2);
        br1.write(this.mVocabulary.length + " words\n");
        int i = 0;
        for (String token : this.mVocabulary){
            br1.write(i + ","+token);
            br1.newLine();
            i++;
        }
        for (i = 0; i < this.mVocabulary.length; i++){
            for (int j = 0; j < this.mVocabulary.length; j++){
                if (this.mBigramCounts[i][j] > 0){
                    br2.write(i+","+j+":"+this.mBigramCounts[i][j]);
                    br2.newLine();
                }
            }
        }
        br1.close();
        br2.close();

    }

    /*
     * @pre: fileName is a legal file path
     */
    public void loadModel(String fileName) throws IOException { // Question 4
        // TODO: implement
        FileReader fr1 = new FileReader(fileName + VOC_FILE_SUFFIX);
        FileReader fr2 = new FileReader(fileName + COUNTS_FILE_SUFFIX);
        BufferedReader br1 = new BufferedReader(fr1);
        BufferedReader br2 = new BufferedReader(fr2);
        
        int num_words = Integer.parseInt(br1.readLine().split(" ")[0]);
        this.mVocabulary = new String[num_words];
        String line = br1.readLine();
        
        while (line != null){
            String[] stuff = line.split(",",2);
            int idx = Integer.parseInt(stuff[0]);
            String token = stuff[1];
            this.mVocabulary[idx] = token;
            line = br1.readLine();
        }
        
        this.mBigramCounts = new int[num_words][num_words];
        line = br2.readLine();
        
        while (line != null){
            String[] stuff = line.split("[,:]");
            int i1 = Integer.parseInt(stuff[0]);
            int i2 = Integer.parseInt(stuff[1]);
            int c = Integer.parseInt(stuff[2]);
            this.mBigramCounts[i1][i2] = c;
            line = br2.readLine();
        }
        br1.close();
        br2.close();
        

    }

    /*
     * @pre: sentence is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: each two words in the sentence are separated with a single space
     * @post: if sentence is probable, according to the model, $ret = true, else, $ret = false
     */
    public boolean isLegalSentence(String sentence) { // Question 5
        if (sentence.isEmpty()) {
            return true;
        }
        String[] tokens = sentence.split(" ");
        if (tokens.length == 1)
            return (findIndex(this.mVocabulary, tokens[0]) != ELEMENT_NOT_FOUND);

        for (int i = 0; i < tokens.length-1; i++){
            int i1 = findIndex(this.mVocabulary, tokens[i]);
            int i2 = findIndex(this.mVocabulary, tokens[i+1]);
            if (i1 == ELEMENT_NOT_FOUND || i2 == ELEMENT_NOT_FOUND || this.mBigramCounts[i1][i2] == 0){
                return false;
            }
        }
        return true;
    }

    ///////////////////////////////////////////////////////////////////////////
    // Queries on the model - already implemented for you.
    // They start working once Questions 1 - 2 are done.
    ///////////////////////////////////////////////////////////////////////////

    /*
     * @pre: word is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = -1 if word is not in vocabulary, otherwise $ret = the index of word in vocabulary
     */
    public int getWordIndex(String word) {
        return findIndex(mVocabulary, word);
    }

    /*
     * @pre: word1, word2 are in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the count for the bigram <word1, word2>. if one of the words does not
     * exist in the vocabulary, $ret = 0
     */
    public int getBigramCount(String word1, String word2) {
        int index1 = getWordIndex(word1);
        int index2 = getWordIndex(word2);
        if (index1 == ELEMENT_NOT_FOUND || index2 == ELEMENT_NOT_FOUND) {
            return 0;
        }
        return mBigramCounts[index1][index2];
    }

    /*
     * @pre: word is in lowercase, and is in mVocabulary
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the word with the lowest vocabulary index that appears most frequently after word
     * (if a bigram starting with word was never seen, $ret will be null)
     */
    public String getMostFrequentProceeding(String word) {
        int[] row = mBigramCounts[getWordIndex(word)];
        int best = ELEMENT_NOT_FOUND;
        for (int i = 0; i < row.length; i++) {
            if (row[i] > 0 && (best == ELEMENT_NOT_FOUND || row[i] > row[best])) {
                best = i;
            }
        }
        return best == ELEMENT_NOT_FOUND ? null : mVocabulary[best];
    }

    /*
     * @pre: arr1.length = arr2.length
     * @post: if arr1 or arr2 are only filled with zeros, $ret = -1, otherwise calculates CosineSim
     */
    public static double calcCosineSim(int[] arr1, int[] arr2) {
        double dot = 0;
        double norm1 = 0;
        double norm2 = 0;
        for (int i = 0; i < arr1.length; i++) {
            dot += (double) arr1[i] * arr2[i];
            norm1 += (double) arr1[i] * arr1[i];
            norm2 += (double) arr2[i] * arr2[i];
        }
        if (norm1 == 0 || norm2 == 0) {
            return -1;
        }
        return dot / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    /*
     * @pre: word is in vocabulary
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = w implies that w is the word with the largest cosineSimilarity(vector for word, vector for w)
     * among all the other words in vocabulary (the lowest index wins a tie)
     */
    public String getClosestWord(String word) {
        int wordIndex = getWordIndex(word);
        int best = ELEMENT_NOT_FOUND;
        double bestSim = 0;
        for (int i = 0; i < mVocabulary.length; i++) {
            if (i == wordIndex) {
                continue;
            }
            double sim = calcCosineSim(mBigramCounts[wordIndex], mBigramCounts[i]);
            if (best == ELEMENT_NOT_FOUND || sim > bestSim) {
                best = i;
                bestSim = sim;
            }
        }
        // A vocabulary with a single word: the closest word is the word itself
        return best == ELEMENT_NOT_FOUND ? word : mVocabulary[best];
    }
}
