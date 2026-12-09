document.addEventListener('DOMContentLoaded', (event) => {
    setupBookmarks();
    const dropdown = document.getElementById('locationSelect');
    const otherInput = document.getElementById('otherLocation');

    document.getElementById('radioButton').addEventListener('click', listenToNextNews);
    document.getElementById('listenNowButton').addEventListener('click', listenNow);
    document.getElementById('whatsNext').addEventListener('click', whatsNext);
    document.getElementById('useCurrentLocationButton').addEventListener('click', getLoc);
    document.getElementById('refreshButton').addEventListener('click', calc);
    document.getElementById('haftarahConnectionButton').addEventListener('click', showHaftarahConnection);
    document.getElementById('closeHaftarahConnectionButton').addEventListener('click', closeHaftarahConnection);
    document.getElementById('haftarahArticleButton').addEventListener('click', openHaftarahArticle);
    document.getElementById('closeHaftarahArticleButton').addEventListener('click', closeHaftarahArticle);

    dropdown.addEventListener('change', function() {
        if (this.value === 'other') {
            alert('הוסף ue, עבור do not use elevation בחישובים - כלומר שקיעה המישורית. אחרת, תוצג השקיעה הנראית');
            otherInput.style.display = 'block';
            otherInput.focus();
        } else {
            otherInput.style.display = 'none';
            otherInput.value = '';
        }
    });

    document.getElementById("todo").addEventListener("focusout", function () {
        saveInput("todo", document.getElementById('todo').value);
    });

    const haftarahDialog = document.getElementById('haftarahConnectionDialog');
    haftarahDialog.addEventListener('click', function(event) {
        if (event.target === haftarahDialog) closeHaftarahConnection();
    });

    const haftarahArticleDialog = document.getElementById('haftarahArticleDialog');
    haftarahArticleDialog.addEventListener('click', function(event) {
        if (event.target === haftarahArticleDialog) closeHaftarahArticle();
    });
})

function setupBookmarks() {
    const cards = Array.from(document.querySelectorAll<HTMLElement>('.card')).filter((card) => {
        const title = card.querySelector('h2, h3')?.textContent?.trim();
        return title !== 'קישורים מהירים' && title !== 'טיפ מהיר';
    });
    const dialog = document.getElementById('bookmarks-dialog') as HTMLDialogElement;
    const list = document.getElementById('bookmark-list');

    cards.forEach((card, index) => {
        card.id = `card-bookmark-${index}`;
        card.classList.add('bookmarkable-card');
    });

    const refreshList = () => {
        list.replaceChildren();
        for (const card of cards) {
            const item = document.createElement('li');
            const link = document.createElement('button');
            link.type = 'button';
            link.className = 'bookmark-link';
            link.textContent = card.querySelector('h2, h3')?.textContent?.trim() || 'כרטיס';
            link.addEventListener('click', () => {
                dialog.close();
                card.scrollIntoView({ behavior: 'smooth', block: 'start' });
            });
            item.append(link);
            list.append(item);
        }
    };

    document.getElementById('bookmarks-button').addEventListener('click', () => {
        refreshList();
        dialog.showModal();
    });
    document.getElementById('close-bookmarks-button').addEventListener('click', () => dialog.close());
    dialog.addEventListener('click', (event) => {
        if (event.target === dialog) dialog.close();
    });
}

function openHaftarahArticle() {
    showHaftarahArticle();
}

function closeHaftarahArticle() {
    const dialog = document.getElementById('haftarahArticleDialog');
    if (typeof dialog.close === 'function') {
        dialog.close();
    } else {
        dialog.removeAttribute('open');
    }
}

let cookieInput = loadInput("zmanim-location");
if (cookieInput !== "") {
    document.getElementById('locationSelect').value = cookieInput;
    if (cookieInput === 'other') {
        document.getElementById('otherLocation').style.display = 'block';
        document.getElementById('otherLocation').value = loadInput("zmanim-location-other");
    }
    else {
        document.getElementById('otherLocation').style.display = 'none';
        document.getElementById('otherLocation').value = '';
    }
}

let todocookieInput = loadInput("todo");
if (todocookieInput !== "") {
    document.getElementById('todo').value = todocookieInput;
}

calc();
