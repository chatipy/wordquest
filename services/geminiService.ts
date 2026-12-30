
import { GoogleGenAI } from "@google/genai";

const ai = new GoogleGenAI({ apiKey: process.env.API_KEY || '' });

export const getHintFromGemini = async (letters: string[], solvedWords: string[], targetWords: string[]) => {
  const missingWords = targetWords.filter(w => !solvedWords.includes(w));
  if (missingWords.length === 0) return null;

  try {
    const response = await ai.models.generateContent({
      model: 'gemini-3-flash-preview',
      contents: `The player is playing a word connect game. 
      Available letters: ${letters.join(', ')}. 
      Target words to find: ${targetWords.join(', ')}. 
      Already found: ${solvedWords.join(', ')}.
      Give a cryptic hint for one of the missing words without revealing the word itself. 
      Keep it very short (under 10 words).`,
    });
    return response.text;
  } catch (err) {
    console.error("Gemini hint failed", err);
    return "Think of a word you haven't used yet!";
  }
};
