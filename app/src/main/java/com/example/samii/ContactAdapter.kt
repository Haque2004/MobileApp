package com.example.samii

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Filter
import android.widget.TextView
import java.util.Locale

class ContactAdapter(context: Context, private var contacts: MutableList<Contact>) :
    ArrayAdapter<Contact>(context, R.layout.item_contact, contacts) {

    private var filteredContacts: MutableList<Contact> = contacts

    override fun getCount(): Int = filteredContacts.size

    override fun getItem(position: Int): Contact? = filteredContacts[position]

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view: View
        val holder: ViewHolder

        if (convertView == null) {
            view = LayoutInflater.from(context).inflate(R.layout.item_contact, parent, false)
            holder = ViewHolder()
            holder.avatarText = view.findViewById(R.id.avatar_text)
            holder.nameText = view.findViewById(R.id.name_text)
            holder.phoneText = view.findViewById(R.id.phone_text)
            view.tag = holder
        } else {
            view = convertView
            holder = view.tag as ViewHolder
        }

        val contact = getItem(position)
        if (contact != null) {
            holder.nameText?.text = contact.name
            holder.phoneText?.text = contact.phone
            holder.avatarText?.text = contact.initial
            
            // Set dynamic color while keeping circular shape
            val color = getColorForLetter(contact.initial[0])
            val background = holder.avatarText?.background as? GradientDrawable
            background?.setColor(color)
        }

        return view
    }

    private fun getColorForLetter(c: Char): Int {
        val colors = intArrayOf(
            Color.parseColor("#F44336"), Color.parseColor("#E91E63"), Color.parseColor("#9C27B0"),
            Color.parseColor("#673AB7"), Color.parseColor("#3F51B5"), Color.parseColor("#2196F3"),
            Color.parseColor("#03A9F4"), Color.parseColor("#00BCD4"), Color.parseColor("#009688"),
            Color.parseColor("#4CAF50"), Color.parseColor("#8BC34A"), Color.parseColor("#CDDC39"),
            Color.parseColor("#FFEB3B"), Color.parseColor("#FFC107"), Color.parseColor("#FF9800"),
            Color.parseColor("#FF5722"), Color.parseColor("#795548"), Color.parseColor("#9E9E9E"),
            Color.parseColor("#607D8B")
        )
        return colors[Math.abs(c.uppercaseChar().code) % colors.size]
    }

    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                val charSearch = constraint.toString()
                val resultList = if (charSearch.isEmpty()) {
                    contacts
                } else {
                    val filteredList = mutableListOf<Contact>()
                    for (row in contacts) {
                        if (row.name.lowercase(Locale.ROOT).contains(charSearch.lowercase(Locale.ROOT))) {
                            filteredList.add(row)
                        }
                    }
                    filteredList
                }
                val filterResults = FilterResults()
                filterResults.values = resultList
                return filterResults
            }

            @Suppress("UNCHECKED_CAST")
            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                filteredContacts = results?.values as MutableList<Contact>
                notifyDataSetChanged()
            }
        }
    }

    private class ViewHolder {
        var avatarText: TextView? = null
        var nameText: TextView? = null
        var phoneText: TextView? = null
    }
}
