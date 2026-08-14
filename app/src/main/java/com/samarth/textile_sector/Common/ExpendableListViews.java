package com.samarth.textile_sector.Common;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.ViewGroup;
import android.widget.ListView;


/**
 * Created by Deeksha Tiwari on 2/6/2017.
 */

public class ExpendableListViews extends ListView {
    public ExpendableListViews(Context context) {
        super(context);
    }

    public ExpendableListViews(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public ExpendableListViews(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev){
        /// Called when a child does not want this parent and its ancestors to intercept touch events.

        return true;
    }
    boolean expanded = true;



    public boolean isExpanded() {
        return expanded;
    }

    public void setExpanded(boolean expanded) {
        this.expanded = expanded;
    }

    @Override
    public void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        if (isExpanded()) {
            int expandSpec = MeasureSpec.makeMeasureSpec(MEASURED_SIZE_MASK,
                    MeasureSpec.AT_MOST);
            super.onMeasure(widthMeasureSpec, expandSpec);

            ViewGroup.LayoutParams params = getLayoutParams();
            params.height = getMeasuredHeight();
        } else {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        }
    }
}
