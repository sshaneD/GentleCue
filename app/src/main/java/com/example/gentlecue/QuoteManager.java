package com.example.gentlecue;

import android.content.Context;

import com.example.gentlecue.data.Database;
import com.example.gentlecue.data.Quote;

public class QuoteManager {

    public static Quote getCurrentQuote(Context context) {
        Database db = new Database(context);
        PreferenceUtil pref = new PreferenceUtil(context);

        int quoteID = pref.getQuoteID();

        if (quoteID <= -1) {
            Quote quote = db.getRandomQuoteFiltered(pref.getSelectedCategories(), pref.getSeenQuotes());
            if (quote != null) {
                pref.setQuoteID(quote.getId());
            }
            return quote;
        }

        return db.getQuoteByID(quoteID);
    }
}