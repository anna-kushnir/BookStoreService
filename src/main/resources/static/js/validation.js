document.querySelectorAll('.custom-validated').forEach(input => {
    input.addEventListener('invalid', function () {
        if (this.validity.valueMissing && this.dataset.msgRequired) {
            this.setCustomValidity(this.dataset.msgRequired);
        } else if (this.validity.tooShort && this.dataset.msgTooShort) {
            this.setCustomValidity(this.dataset.msgTooShort);
        } else if (this.validity.tooLong && this.dataset.msgTooLong) {
            this.setCustomValidity(this.dataset.msgTooLong);
        } else if (this.validity.rangeUnderflow && this.dataset.msgTooSmall) {
            this.setCustomValidity(this.dataset.msgTooSmall);
        } else if ((this.validity.patternMismatch || this.validity.typeMismatch) && this.dataset.msgBadFormat) {
            this.setCustomValidity(this.dataset.msgBadFormat);
        } else {
            this.setCustomValidity('');
        }
    });

    input.addEventListener('input', function () {
        this.setCustomValidity('');
    });
});