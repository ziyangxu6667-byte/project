# Reading Tracker

## Project Description
This application allows users to record and manage books they have read, and track their reading progress.  
- Users can add or delete books  
- Update a book's reading progress.  
- Mark books as completed. 
- View statistics, such as the number of books completed.

## Target Users
- Students: They often need to read multiple textbooks, reference books, and extracurricular materials simultaneously. The app helps them clearly track reading progress and avoid forgetting.  
- Book club members: Club members often collectively read and discuss multiple books. This app can track everyone's reading progress and tally the number of books completed.  
- Individuals who enjoy daily reading: Many people read several novels, essays, or reference books simultaneously and sometimes forget which chapter they left off. This app makes it easy to check progress and gain a sense of accomplishment upon completion.  
- Professionals: Such as researchers, writers, or educators who need to organize and manage reference books. The app helps them quickly see which books they're currently reading and which they've completed.

## Motivation
-I often read multiple books simultaneously, but sometimes forget where I left off. Building such an app not only helps me manage my reading but also teaches me how to separate data models from user interfaces—a practical and interesting challenge.  

## User Stories
- As a user, I want to be able to add a book to my reading list so I can start tracking my progress on it.  
- As a user, I want to be able to view my reading list and see all the books I'm currently reading and have finished.  
- As a user, I want to be able to update the current reading progress for a book.  
- As a user, I want to be able to mark a book as completed. 
- As a user, I want to be able to remove a book from my reading list.  
- As a user, I want to be able to count the number of books I've completed.
- As a user, when I start the application, I want to have the option to load my reading list from a file so that I can resume exactly where I left off.
- As a user, when I select the quit option from the application menu, I want to be reminded to save my reading list to a file and have the option to do so or not.

# Instructions for End User

- You can view the panel that displays the books that have already been added to the reading list by opening the main window of the application; all books are shown in the centre list panel.

- You can generate the first required action related to the user story "adding multiple Xs to a Y" by clicking the **"Add Book"** button, then entering the book title and total number of pages in the dialog that appears and confirming.

- You can generate the second required action related to the user story "adding multiple Xs to a Y" by selecting a book in the list and clicking the **"Show Completed Only"** / **"Show All"** buttons to filter the list between all books and only those that satisfy the criterion of being completed.

- You can locate my visual component by looking at the **progress panel** at the bottom of the window, which displays a bar/graph indicating the proportion of books that have been completed.

- You can save the state of my application by choosing **File → Save** from the menu bar (this writes your current reading list to the JSON file on disk).

- You can reload the state of my application by choosing **File → Load** from the menu bar when the application starts (this reads the previously saved reading list from the JSON file).

# Pahse4: Task2 
Fri Nov 28 13:54:51 PST 2025
Added book: a

Fri Nov 28 13:54:51 PST 2025
Updated progress: b to 40/40

Fri Nov 28 13:54:51 PST 2025
Completed book: b

Fri Nov 28 13:54:51 PST 2025
Added book: b

Fri Nov 28 13:54:51 PST 2025
Cleared reading list

Fri Nov 28 13:54:51 PST 2025
Added book: a

Fri Nov 28 13:54:51 PST 2025
Added book: b

# Phase 4: Task 3
If I had the time, I'd refactor the model to stop exposing mutable internals and centralize progress updates. Like, instead of having the UI directly update a selected book’s progress, ReadingTracker should handle it all—add a method like updateProgress(title, page), or updateProgress(Book, page), and let the tracker manage state changes in one place. That way, we cut down the tight link between the UI and book objects, plus it’s easier to enforce consistency and logging in one spot.

Also, maybe break out the save/load stuff into a small service or controller class, separate from the UI flow. It’d handle loading, saving, or swapping the whole booklist in the tracker (think replaceAllBooks(...)). That keeps ReadingTrackerGUI focused on UI and dialogs, while the model and storage layers cleanly deal with state and file ops.
